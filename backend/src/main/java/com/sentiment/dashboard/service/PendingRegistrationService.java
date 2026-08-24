package com.sentiment.dashboard.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sentiment.dashboard.dto.RegisterRequest;
import com.sentiment.dashboard.model.PendingRegistration;
import com.sentiment.dashboard.repository.PendingRegistrationRepository;

@Service
public class PendingRegistrationService {

    @Autowired
    private PendingRegistrationRepository repository;

    public void save(RegisterRequest request) {

        repository.deleteByEmail(request.getEmail());

        PendingRegistration pending = new PendingRegistration();

        pending.setUserId(request.getUserId());
        pending.setUsername(request.getUsername());
        pending.setMobileNumber(request.getMobileNumber());
        pending.setEmail(request.getEmail());
        pending.setPassword(request.getPassword());

        pending.setBusinessType(request.getBusinessType());
        pending.setOtherBusinessType(request.getOtherBusinessType());

        pending.setCreatedAt(LocalDateTime.now());

        repository.save(pending);
    }

    public PendingRegistration getByEmail(String email) {

        return repository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Pending registration not found"));
    }

    public void delete(String email) {
        repository.deleteByEmail(email);
    }
}