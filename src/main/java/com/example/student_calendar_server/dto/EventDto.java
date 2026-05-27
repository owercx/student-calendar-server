package com.example.student_calendar_server.dto;

import lombok.Data;

@Data
public class EventDto {
    private Long id;
    private String title;
    private String place;
    private String description;
    private Long dateTime;
    private String userLogin;
    private Integer notificationFlags;
}