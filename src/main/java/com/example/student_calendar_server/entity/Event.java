package com.example.student_calendar_server.entity;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "events", indexes = {
        @Index(columnList = "userLogin"),
        @Index(columnList = "dateTime")
})
@Data
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String place;
    private String description;
    private Long dateTime; // Unix timestamp

    @Column(name = "user_login")
    private String userLogin;

    private Integer notificationFlags; // битовая маска
}