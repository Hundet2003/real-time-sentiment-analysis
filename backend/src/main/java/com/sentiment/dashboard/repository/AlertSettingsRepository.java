package com.sentiment.dashboard.repository;

import com.sentiment.dashboard.model.AlertSettings;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlertSettingsRepository
        extends MongoRepository<AlertSettings, String> {
}