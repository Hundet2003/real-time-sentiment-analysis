package com.sentiment.dashboard.repository;

import com.sentiment.dashboard.model.AlertEvent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertEventRepository
        extends MongoRepository<AlertEvent, String> {

    List<AlertEvent> findAllByOrderByTriggeredAtDesc();
}