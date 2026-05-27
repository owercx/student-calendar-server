package com.example.student_calendar_server.dto;

import lombok.Data;

@Data
public class CompletedEventDto {
    private Long id;
    private String userLogin;
    private Long eventId;
    private Long completedAt;
    private EventDto event;
}