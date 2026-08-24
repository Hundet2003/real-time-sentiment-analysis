package com.sentiment.dashboard.service;

import com.sentiment.dashboard.model.AlertEvent;
import com.sentiment.dashboard.model.AlertSettings;
import com.sentiment.dashboard.repository.AlertEventRepository;
import com.sentiment.dashboard.repository.AlertSettingsRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {

    private final AlertSettingsRepository settingsRepository;
    private final AlertEventRepository eventRepository;

    public AlertService(
            AlertSettingsRepository settingsRepository,
            AlertEventRepository eventRepository
    ) {
        this.settingsRepository = settingsRepository;
        this.eventRepository = eventRepository;
    }

    public AlertSettings getSettings() {
        return settingsRepository.findById("default")
                .orElseGet(() -> settingsRepository.save(new AlertSettings()));
    }

    public AlertSettings updateThreshold(double threshold) {

        if (threshold < 0 || threshold > 100) {
            throw new RuntimeException(
                    "Threshold must be between 0 and 100."
            );
        }

        AlertSettings settings = getSettings();
        settings.setNegativeThreshold(threshold);

        return settingsRepository.save(settings);
    }

    public AlertEvent evaluateAlert(double negativePercentage) {

        AlertSettings settings = getSettings();

        boolean crossedThreshold =
                negativePercentage >= settings.getNegativeThreshold();

        if (crossedThreshold && !settings.isAlertActive()) {

            String message = String.format(
                    "Negative feedback is %.2f%%, which is above the configured threshold of %.2f%%.",
                    negativePercentage,
                    settings.getNegativeThreshold()
            );

            AlertEvent event = new AlertEvent(
                    negativePercentage,
                    settings.getNegativeThreshold(),
                    message
            );

            settings.setAlertActive(true);
            settingsRepository.save(settings);

            return eventRepository.save(event);
        }

        if (!crossedThreshold && settings.isAlertActive()) {
            settings.setAlertActive(false);
            settingsRepository.save(settings);
        }

        return null;
    }

    public List<AlertEvent> getAlertHistory() {
        return eventRepository.findAllByOrderByTriggeredAtDesc();
    }

    public boolean isAlertActive() {
        return getSettings().isAlertActive();
    }

    public AlertEvent getLatestAlert() {
        List<AlertEvent> alerts = getAlertHistory();

        if (alerts.isEmpty()) {
            return null;
        }

        return alerts.get(0);
    }
}