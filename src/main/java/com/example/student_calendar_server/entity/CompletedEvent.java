package com.example.student_calendar_server.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "completed_events", indexes = {
        @Index(columnList = "userLogin"),
        @Index(columnList = "eventId")
})
@Data
public class CompletedEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_login")
    private String userLogin;

    @Column(name = "event_id")
    private Long eventId;

    private Long completedAt; // timestamp выполнения
}