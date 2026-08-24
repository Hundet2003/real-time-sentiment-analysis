package com.sentiment.dashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "alert_settings")
public class AlertSettings {

    @Id
    private String id = "default";

    private double negativeThreshold = 30.0;
    private boolean alertActive = false;

    public AlertSettings() {
    }

    public String getId() {
        return id;
    }

    public double getNegativeThreshold() {
        return negativeThreshold;
    }

    public void setNegativeThreshold(double negativeThreshold) {
        this.negativeThreshold = negativeThreshold;
    }

    public boolean isAlertActive() {
        return alertActive;
    }

    public void setAlertActive(boolean alertActive) {
        this.alertActive = alertActive;
    }
}