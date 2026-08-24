package com.sentiment.dashboard.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// This maps EXACTLY to the FeedbackResult class in your Python main.py
public class NlpResponse {
    
    @JsonProperty("original_text")
    private String originalText;
    
    @JsonProperty("cleaned_text")
    private String cleanedText;
    
    private String sentiment;
    
    @JsonProperty("confidence_score")
    private Double confidenceScore;
    
    private List<String> keywords;

    // Getters
    public String getOriginalText() { return originalText; }
    public String getCleanedText() { return cleanedText; }
    public String getSentiment() { return sentiment; }
    public Double getConfidenceScore() { return confidenceScore; }
    public List<String> getKeywords() { return keywords; }
}