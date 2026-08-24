package com.sentiment.dashboard.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "alerts")
public class AlertEvent {

    @Id
    private String id;

    private double negativePercentage;
    private double threshold;
    private String message;

    @Indexed
    private Date triggeredAt = new Date();

    public AlertEvent() {
    }

    public AlertEvent(
            double negativePercentage,
            double threshold,
            String message
    ) {
        this.negativePercentage = negativePercentage;
        this.threshold = threshold;
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public double getNegativePercentage() {
        return negativePercentage;
    }

    public void setNegativePercentage(double negativePercentage) {
        this.negativePercentage = negativePercentage;
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getTriggeredAt() {
        return triggeredAt;
    }

    public void setTriggeredAt(Date triggeredAt) {
        this.triggeredAt = triggeredAt;
    }
}