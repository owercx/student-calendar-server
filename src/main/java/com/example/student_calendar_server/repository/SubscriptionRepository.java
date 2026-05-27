package com.example.student_calendar_server.repository;

import com.example.student_calendar_server.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findBySubscriberLogin(String subscriberLogin);
    void deleteBySubscriberLoginAndElderLogin(String subscriberLogin, String elderLogin);
    boolean existsBySubscriberLoginAndElderLogin(String subscriberLogin, String elderLogin);
}