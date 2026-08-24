package com.sentiment.dashboard.dto;

import jakarta.validation.constraints.NotBlank;

public class FeedbackRequest {

    @NotBlank
    private String feedbackText;

    @NotBlank
    private String source;

    public FeedbackRequest() {
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}