package com.example.student_calendar_server.repository;

import com.example.student_calendar_server.entity.CompletedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompletedEventRepository extends JpaRepository<CompletedEvent, Long> {
    List<CompletedEvent> findByUserLogin(String userLogin);
    boolean existsByUserLoginAndEventId(String userLogin, Long eventId);
    void deleteByUserLoginAndEventId(String userLogin, Long eventId);
}