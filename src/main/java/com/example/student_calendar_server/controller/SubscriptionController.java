package com.example.student_calendar_server.controller;

import com.example.student_calendar_server.dto.SubscriptionDto;
import com.example.student_calendar_server.entity.Subscription;
import com.example.student_calendar_server.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @GetMapping
    public List<String> getSubscriptions(@RequestParam String subscriberLogin) {
        return subscriptionRepository.findBySubscriberLogin(subscriberLogin)
                .stream().map(Subscription::getElderLogin).collect(Collectors.toList());
    }

    @PostMapping
    public void subscribe(@RequestBody SubscriptionDto dto) {
        if (!subscriptionRepository.existsBySubscriberLoginAndElderLogin(dto.getSubscriberLogin(), dto.getElderLogin())) {
            Subscription sub = new Subscription();
            sub.setSubscriberLogin(dto.getSubscriberLogin());
            sub.setElderLogin(dto.getElderLogin());
            subscriptionRepository.save(sub);
        }
    }

    // внутри SubscriptionController
    @DeleteMapping
    @Transactional
    public void unsubscribe(@RequestParam String subscriberLogin, @RequestParam String elderLogin) {
        subscriptionRepository.deleteBySubscriberLoginAndElderLogin(subscriberLogin, elderLogin);
    }
}