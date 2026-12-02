package com.interntrack.notifications.controller;

import com.interntrack.notifications.dto.EmailNotificationRequest;
import com.interntrack.notifications.dto.EmailNotificationResponse;
import com.interntrack.notifications.service.EmailNotificationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class EmailNotificationController {

    private final EmailNotificationService emailNotificationService;

    public EmailNotificationController(
            EmailNotificationService emailNotificationService) {

        this.emailNotificationService = emailNotificationService;
    }

    @PostMapping("/email")
    public ResponseEntity<EmailNotificationResponse> sendEmail(
            @Valid @RequestBody EmailNotificationRequest request) {

        EmailNotificationResponse response =
                emailNotificationService.send(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
