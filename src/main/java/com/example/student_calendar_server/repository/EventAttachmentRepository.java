package com.example.student_calendar_server.repository;

import com.example.student_calendar_server.entity.EventAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventAttachmentRepository extends JpaRepository<EventAttachment, Long> {
    List<EventAttachment> findByEventId(Long eventId);
    void deleteByEventId(Long eventId);
}