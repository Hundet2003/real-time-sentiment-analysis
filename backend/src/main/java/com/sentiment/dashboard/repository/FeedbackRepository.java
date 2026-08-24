package com.sentiment.dashboard.repository;

import com.sentiment.dashboard.model.Feedback;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository
        extends MongoRepository<Feedback, String> {

    List<Feedback> findBySentiment(String sentiment);

    List<Feedback> findByBatchId(String batchId);

    List<Feedback> findByClientEmail(String clientEmail);

    List<Feedback> findByClientEmailOrderByCreatedAtDesc(
            String clientEmail
    );

    long countByClientEmail(String clientEmail);

    void deleteByClientEmail(String clientEmail);
}