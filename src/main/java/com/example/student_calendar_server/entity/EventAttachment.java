package com.example.student_calendar_server.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "event_attachments", indexes = {
        @Index(columnList = "eventId")
})
@Data
public class EventAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id")
    private Long eventId;

    private String fileName; // оригинальное имя
    private String filePath; // путь на сервере
    private String mimeType;
    private Long fileSize;
}