package com.sentiment.dashboard.service;

import com.sentiment.dashboard.dto.FeedbackInput;
import com.sentiment.dashboard.model.Feedback;
import com.sentiment.dashboard.model.NlpResponse;
import com.sentiment.dashboard.repository.FeedbackRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Value("${nlp.service.url}")
    private String nlpServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Sends feedback to the NLP service and saves it only for the
     * currently logged-in client.
     */
    public List<Feedback> processAndSaveFeedback(
            List<FeedbackInput> feedbackInputs,
            String clientEmail
    ) {
        if (clientEmail == null || clientEmail.isBlank()) {
            throw new RuntimeException("Client email is required.");
        }

        List<FeedbackInput> validInputs = feedbackInputs.stream()
                .filter(input -> input.feedbackText() != null)
                .filter(input -> input.feedbackText().trim().length() >= 3)
                .toList();

        if (validInputs.isEmpty()) {
            throw new RuntimeException(
                    "No valid feedback entries found. "
                            + "Each entry must have at least 3 characters."
            );
        }

        List<String> rawFeedbackList = validInputs.stream()
                .map(FeedbackInput::feedbackText)
                .toList();

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("feedback", rawFeedbackList);

        String endpoint = nlpServiceUrl + "/process";

        NlpResponse[] pythonResults;

        try {
            pythonResults = restTemplate.postForObject(
                    endpoint,
                    requestBody,
                    NlpResponse[].class
            );
        } catch (RestClientException ex) {
            System.err.println("NLP request failed: " + endpoint);
            ex.printStackTrace();

            throw new RuntimeException(
                    "NLP service is unavailable. Please try again in a moment. "
                            + ex.getMessage(),
                    ex
            );
        }

        if (pythonResults == null) {
            throw new RuntimeException(
                    "NLP service did not return analysis results."
            );
        }

        if (pythonResults.length != validInputs.size()) {
            throw new RuntimeException(
                    "NLP service returned incomplete analysis results."
            );
        }

        String batchId = UUID.randomUUID().toString();
        List<Feedback> feedbackToSave = new ArrayList<>();

        for (int i = 0; i < pythonResults.length; i++) {
            NlpResponse result = pythonResults[i];
            FeedbackInput input = validInputs.get(i);

            Feedback feedback = new Feedback();

            feedback.setFeedbackText(result.getOriginalText());
            feedback.setCleanedText(result.getCleanedText());
            feedback.setSentiment(result.getSentiment());
            feedback.setConfidenceScore(result.getConfidenceScore());
            feedback.setKeywords(result.getKeywords());

            feedback.setSource(
                    input.source() == null || input.source().isBlank()
                            ? "csv_upload"
                            : input.source()
            );

            feedback.setDate(input.date());

            feedback.setIndustry(
                    input.industry() == null || input.industry().isBlank()
                            ? "General"
                            : input.industry()
            );

            // This is the important client-data isolation field.
            feedback.setClientEmail(clientEmail);

            feedback.setBatchId(batchId);

            feedbackToSave.add(feedback);
        }

        return feedbackRepository.saveAll(feedbackToSave);
    }

    /**
     * Used by POST /api/client/feedback.
     */
    public Feedback submitFeedback(
            String feedbackText,
            String source,
            String clientEmail
    ) {
        List<FeedbackInput> feedbackInputs = List.of(
                new FeedbackInput(
                        feedbackText,
                        source,
                        null,
                        "General"
                )
        );

        List<Feedback> savedFeedback = processAndSaveFeedback(
                feedbackInputs,
                clientEmail
        );

        return savedFeedback.get(0);
    }
}