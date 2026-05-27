package com.example.student_calendar_server.controller;

import com.example.student_calendar_server.dto.ChangeLoginRequest;
import com.example.student_calendar_server.dto.ChangePasswordRequest;
import com.example.student_calendar_server.dto.LoginRequest;
import com.example.student_calendar_server.dto.UserDto;
import com.example.student_calendar_server.entity.User;
import com.example.student_calendar_server.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserDto userDto) {
        if (userRepository.existsByLogin(userDto.getLogin())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Логин уже занят");
        }
        User user = new User();
        user.setLogin(userDto.getLogin());
        // Хешируем пароль перед сохранением
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        user.setElder(userDto.isElder());
        user.setGroup(userDto.getGroup());
        userRepository.save(user);
        return ResponseEntity.ok(convertToDto(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepository.findByLogin(request.getLogin()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Пользователь с таким логином не найден");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Неверный пароль");
        }
        return ResponseEntity.ok(convertToDto(user));
    }

    @GetMapping("/{login}")
    public ResponseEntity<UserDto> getUser(@PathVariable String login) {
        User user = userRepository.findByLogin(login).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(convertToDto(user));
    }

    @PutMapping("/{login}")
    public ResponseEntity<?> updateUser(@PathVariable String login, @RequestBody UserDto userDto) {
        User user = userRepository.findByLogin(login).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        if (user.isElder()) {
            user.setGroup(userDto.getGroup());
        }
        // Пароль не меняем через этот метод
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{oldLogin}/change-login")
    @Transactional
    public ResponseEntity<?> changeLogin(@PathVariable String oldLogin, @RequestBody ChangeLoginRequest request) {
        User user = userRepository.findByLogin(oldLogin).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        if (userRepository.existsByLogin(request.getNewLogin())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Логин уже занят");
        }
        user.setLogin(request.getNewLogin());
        userRepository.save(user);
        // Каскадное обновление в связанных таблицах
        entityManager.createNativeQuery("UPDATE events SET user_login = :newLogin WHERE user_login = :oldLogin")
                .setParameter("newLogin", request.getNewLogin())
                .setParameter("oldLogin", oldLogin)
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE subscriptions SET subscriber_login = :newLogin WHERE subscriber_login = :oldLogin")
                .setParameter("newLogin", request.getNewLogin())
                .setParameter("oldLogin", oldLogin)
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE subscriptions SET elder_login = :newLogin WHERE elder_login = :oldLogin")
                .setParameter("newLogin", request.getNewLogin())
                .setParameter("oldLogin", oldLogin)
                .executeUpdate();
        entityManager.createNativeQuery("UPDATE completed_events SET user_login = :newLogin WHERE user_login = :oldLogin")
                .setParameter("newLogin", request.getNewLogin())
                .setParameter("oldLogin", oldLogin)
                .executeUpdate();
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{login}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable String login, @RequestBody ChangePasswordRequest request) {
        User user = userRepository.findByLogin(login).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Текущий пароль неверен");
        }
        // Хешируем новый пароль
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/elders")
    public List<UserDto> getAllElders() {
        return userRepository.findByIsElderTrue()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/elders/search")
    public List<UserDto> searchElders(@RequestParam String query) {
        return userRepository.searchElders(query)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setLogin(user.getLogin());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setElder(user.isElder());
        dto.setGroup(user.getGroup());
        // Пароль не возвращаем
        return dto;
    }
}