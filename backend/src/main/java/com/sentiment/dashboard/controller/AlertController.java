package com.sentiment.dashboard.controller;

import com.sentiment.dashboard.model.AlertEvent;
import com.sentiment.dashboard.model.AlertSettings;
import com.sentiment.dashboard.service.AlertService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public List<AlertEvent> getAlertHistory() {
        return alertService.getAlertHistory();
    }

    @GetMapping("/settings")
    public AlertSettings getSettings() {
        return alertService.getSettings();
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActiveAlert() {

        if (!alertService.isAlertActive()) {
            return ResponseEntity.ok(
                    Map.of("active", false)
            );
        }

        AlertEvent latestAlert = alertService.getLatestAlert();

        return ResponseEntity.ok(
                Map.of(
                        "active", true,
                        "alert", latestAlert
                )
        );
    }

    @PutMapping("/threshold")
    public AlertSettings updateThreshold(
            @RequestBody Map<String, Double> request
    ) {
        Double threshold = request.get("threshold");

        if (threshold == null) {
            throw new RuntimeException(
                    "Threshold is required."
            );
        }

        return alertService.updateThreshold(threshold);
    }
}