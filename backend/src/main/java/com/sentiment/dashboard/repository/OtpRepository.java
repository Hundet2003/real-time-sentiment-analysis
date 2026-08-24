package com.sentiment.dashboard.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.sentiment.dashboard.model.Otp;

@Repository
public interface OtpRepository extends MongoRepository<Otp, String> {

    Optional<Otp> findTopByEmailAndPurposeOrderByCreatedAtDesc(String email, String purpose);
    
     Optional<Otp> findByEmail(String email);

    void deleteByEmail(String email);
}