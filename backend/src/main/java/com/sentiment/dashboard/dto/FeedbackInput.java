package com.sentiment.dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FeedbackInput(

        @NotBlank(message = "Feedback text is required.")
        @Size(min = 3, message = "Feedback must contain at least 3 characters.")
        String feedbackText,

        String source,

        String date,

        String industry
) {
}