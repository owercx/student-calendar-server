package com.example.student_calendar_server.repository;

import com.example.student_calendar_server.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByUserLoginAndDateTimeBetween(String userLogin, long start, long end);

    @Query("SELECT e FROM Event e WHERE e.userLogin IN :logins AND e.dateTime BETWEEN :start AND :end")
    List<Event> findByUserLoginsAndDateTimeBetween(@Param("logins") List<String> logins, long start, long end);

    long countByUserLoginAndDateTimeBetween(String userLogin, long start, long end);
}