package com.example.student_calendar_server.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "subscriptions", indexes = {
        @Index(columnList = "subscriberLogin"),
        @Index(columnList = "elderLogin")
})
@Data
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subscriber_login")
    private String subscriberLogin;

    @Column(name = "elder_login")
    private String elderLogin;
}