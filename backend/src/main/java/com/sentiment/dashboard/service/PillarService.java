package com.sentiment.dashboard.service;

import com.sentiment.dashboard.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PillarService {

    private static final Map<String, List<String>> PILLAR_KEYWORDS = Map.of(
            "Customer Support", List.of(
                    "support", "service", "agent", "staff",
                    "response", "help", "customer care"
            ),
            "Delivery", List.of(
                    "delivery", "shipping", "courier", "arrived",
                    "late", "fast", "package"
            ),
            "Pricing", List.of(
                    "price", "pricing", "cost", "expensive",
                    "cheap", "discount", "value"
            ),
            "Product Quality", List.of(
                    "quality", "product", "broken", "damaged",
                    "excellent", "durable", "defective"
            ),
            "Overall Experience", List.of(
                    "experience", "recommend", "satisfied",
                    "happy", "disappointed", "great", "terrible"
            )
    );

    public Map<String, Double> calculatePillarScores(List<Feedback> feedbackList) {

        Map<String, Double> scoreTotals = new LinkedHashMap<>();
        Map<String, Integer> scoreCounts = new LinkedHashMap<>();

        for (String pillar : PILLAR_KEYWORDS.keySet()) {
            scoreTotals.put(pillar, 0.0);
            scoreCounts.put(pillar, 0);
        }

        for (Feedback feedback : feedbackList) {

            String searchableText = (
                    feedback.getFeedbackText() + " " +
                    String.join(" ", feedback.getKeywords() == null
                            ? List.of()
                            : feedback.getKeywords())
            ).toLowerCase();

            double sentimentScore = switch (
                    feedback.getSentiment().toLowerCase()
            ) {
                case "positive" -> 100.0;
                case "neutral" -> 50.0;
                default -> 0.0;
            };

            for (Map.Entry<String, List<String>> entry :
                    PILLAR_KEYWORDS.entrySet()) {

                boolean matchesPillar = entry.getValue().stream()
                        .anyMatch(searchableText::contains);

                if (matchesPillar) {
                    String pillar = entry.getKey();

                    scoreTotals.put(
                            pillar,
                            scoreTotals.get(pillar) + sentimentScore
                    );

                    scoreCounts.put(
                            pillar,
                            scoreCounts.get(pillar) + 1
                    );
                }
            }
        }

        Map<String, Double> result = new LinkedHashMap<>();

        for (String pillar : PILLAR_KEYWORDS.keySet()) {
            int count = scoreCounts.get(pillar);

            result.put(
                    pillar,
                    count == 0
                            ? 0.0
                            : Math.round(
                                (scoreTotals.get(pillar) / count) * 100.0
                              ) / 100.0
            );
        }

        return result;
    }
}