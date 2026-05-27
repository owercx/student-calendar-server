package com.example.student_calendar_server.controller;

import com.example.student_calendar_server.dto.CompletedEventDto;
import com.example.student_calendar_server.dto.EventDto;
import com.example.student_calendar_server.entity.CompletedEvent;
import com.example.student_calendar_server.entity.Event;
import com.example.student_calendar_server.repository.CompletedEventRepository;
import com.example.student_calendar_server.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/completed")
public class CompletedEventController {

    @Autowired
    private CompletedEventRepository completedEventRepository;

    @Autowired
    private EventRepository eventRepository;

    @GetMapping
    public List<CompletedEventDto> getCompleted(@RequestParam String userLogin) {
        return completedEventRepository.findByUserLogin(userLogin)
                .stream()
                .map(ce -> {
                    Event event = eventRepository.findById(ce.getEventId()).orElse(null);
                    CompletedEventDto dto = new CompletedEventDto();
                    dto.setId(ce.getId());
                    dto.setUserLogin(ce.getUserLogin());
                    dto.setEventId(ce.getEventId());
                    dto.setCompletedAt(ce.getCompletedAt());
                    if (event != null) {
                        dto.setEvent(convertEventToDto(event));
                    }
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @PostMapping
    public void markCompleted(@RequestBody CompletedEventDto dto) {
        if (!completedEventRepository.existsByUserLoginAndEventId(dto.getUserLogin(), dto.getEventId())) {
            CompletedEvent ce = new CompletedEvent();
            ce.setUserLogin(dto.getUserLogin());
            ce.setEventId(dto.getEventId());
            ce.setCompletedAt(System.currentTimeMillis());
            completedEventRepository.save(ce);
        }
    }

    @DeleteMapping
    public void unmarkCompleted(@RequestParam String userLogin, @RequestParam Long eventId) {
        completedEventRepository.deleteByUserLoginAndEventId(userLogin, eventId);
    }

    private EventDto convertEventToDto(Event event) {
        EventDto dto = new EventDto();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setPlace(event.getPlace());
        dto.setDescription(event.getDescription());
        dto.setDateTime(event.getDateTime());
        dto.setUserLogin(event.getUserLogin());
        dto.setNotificationFlags(event.getNotificationFlags());
        return dto;
    }
}