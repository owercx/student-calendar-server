package com.example.student_calendar_server.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String login;
    private String password;
}
