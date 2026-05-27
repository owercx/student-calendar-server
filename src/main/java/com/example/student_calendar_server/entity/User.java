package com.example.student_calendar_server.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users", indexes = {
        @Index(columnList = "login"),
        @Index(columnList = "is_elder")
})
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String login;

    @Column(nullable = false)
    private String password;

    private String firstName;
    private String lastName;
    private String email;

    @Column(name = "is_elder")
    private boolean isElder;

    @Column(name = "`group`")
    private String group;
}