package com.example.student_calendar_server.repository;

import com.example.student_calendar_server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByLogin(String login);
    boolean existsByLogin(String login);
    List<User> findByIsElderTrue();

    @Query(value = "SELECT * FROM users WHERE is_elder = 1 AND (LOWER(first_name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(last_name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(`group`) LIKE LOWER(CONCAT('%', :query, '%')))", nativeQuery = true)
    List<User> searchElders(@Param("query") String query);
}