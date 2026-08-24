package com.sentiment.dashboard.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.sentiment.dashboard.model.PendingRegistration;

@Repository
public interface PendingRegistrationRepository
        extends MongoRepository<PendingRegistration, String> {

    Optional<PendingRegistration> findByEmail(String email);

    void deleteByEmail(String email);

    boolean existsByEmail(String email);
}