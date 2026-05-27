package com.example.student_calendar_server.dto;

import lombok.Data;

@Data
public class SubscriptionDto {
    private String subscriberLogin;
    private String elderLogin;
}