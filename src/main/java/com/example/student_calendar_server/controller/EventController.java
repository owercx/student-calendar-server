package com.example.student_calendar_server.controller;

import com.example.student_calendar_server.dto.EventDto;
import com.example.student_calendar_server.entity.Event;
import com.example.student_calendar_server.entity.Subscription;
import com.example.student_calendar_server.repository.EventRepository;
import com.example.student_calendar_server.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    private static final int MAX_EVENTS_PER_DAY = 5;

    private long getStartOfDay(long dateTime) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateTime);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        Event event = eventRepository.findById(id).orElse(null);
        if (event == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(convertToDto(event));
    }

    private long getEndOfDay(long dateTime) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dateTime);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    // Получение событий конкретного пользователя за месяц
    @GetMapping
    public List<EventDto> getEventsForUser(@RequestParam int year, @RequestParam int month, @RequestParam String userLogin) {
        Calendar start = Calendar.getInstance();
        start.set(year, month, 1, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);
        long startTime = start.getTimeInMillis();
        Calendar end = Calendar.getInstance();
        end.set(year, month, start.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        end.set(Calendar.MILLISECOND, 999);
        long endTime = end.getTimeInMillis();
        return eventRepository.findByUserLoginAndDateTimeBetween(userLogin, startTime, endTime)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/subscribed")
    public List<EventDto> getSubscribedEvents(@RequestParam int year,
                                              @RequestParam int month,
                                              @RequestParam String userLogin
    ) {
        List<String> elderLogins = subscriptionRepository.findBySubscriberLogin(userLogin)
                .stream()
                .map(Subscription::getElderLogin)
                .collect(Collectors.toList());
        elderLogins.add(userLogin);
        Calendar start = Calendar.getInstance();
        start.set(year, month, 1, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);
        long startTime = start.getTimeInMillis();
        Calendar end = Calendar.getInstance();
        end.set(year, month, start.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        end.set(Calendar.MILLISECOND, 999);
        long endTime = end.getTimeInMillis();
        return eventRepository.findByUserLoginsAndDateTimeBetween(elderLogins, startTime, endTime)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<?> createEvent(@RequestBody EventDto eventDto) {

        long startDay = getStartOfDay(eventDto.getDateTime());
        long endDay = getEndOfDay(eventDto.getDateTime());
        long count = eventRepository.countByUserLoginAndDateTimeBetween(eventDto.getUserLogin(), startDay, endDay);
        if (count >= MAX_EVENTS_PER_DAY) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Превышен лимит событий в день (не более 5)");
        }
        Event event = convertToEntity(eventDto);
        event.setId(null);
        event = eventRepository.save(event);
        return ResponseEntity.ok(convertToDto(event));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEvent(@PathVariable Long id, @RequestBody EventDto eventDto) {
        Event existing = eventRepository.findById(id).orElse(null);
        if (existing == null) return ResponseEntity.notFound().build();
        // При обновлении даты проверяем лимит (исключая текущее событие)
        long startDay = getStartOfDay(eventDto.getDateTime());
        long endDay = getEndOfDay(eventDto.getDateTime());
        long count = eventRepository.countByUserLoginAndDateTimeBetween(eventDto.getUserLogin(), startDay, endDay);
        if (count >= MAX_EVENTS_PER_DAY && (existing.getDateTime() < startDay || existing.getDateTime() > endDay)) {
            // Если новая дата отличается от старой и лимит превышен
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Превышен лимит событий в день (не более 5)");
        }
        existing.setTitle(eventDto.getTitle());
        existing.setPlace(eventDto.getPlace());
        existing.setDescription(eventDto.getDescription());
        existing.setDateTime(eventDto.getDateTime());
        existing.setNotificationFlags(eventDto.getNotificationFlags());
        eventRepository.save(existing);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        if (!eventRepository.existsById(id)) return ResponseEntity.notFound().build();
        eventRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    private EventDto convertToDto(Event event) {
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

    private Event convertToEntity(EventDto dto) {
        Event event = new Event();
        event.setId(dto.getId());
        event.setTitle(dto.getTitle());
        event.setPlace(dto.getPlace());
        event.setDescription(dto.getDescription());
        event.setDateTime(dto.getDateTime());
        event.setUserLogin(dto.getUserLogin());
        event.setNotificationFlags(dto.getNotificationFlags());
        return event;
    }
}