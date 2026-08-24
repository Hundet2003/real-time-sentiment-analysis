package com.sentiment.dashboard.controller;

import com.sentiment.dashboard.dto.FeedbackInput;
import com.sentiment.dashboard.dto.FeedbackRequest;
import com.sentiment.dashboard.model.Feedback;
import com.sentiment.dashboard.repository.FeedbackRepository;
import com.sentiment.dashboard.service.AlertService;
import com.sentiment.dashboard.service.FeedbackService;
import com.sentiment.dashboard.service.PillarService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.bson.types.ObjectId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private PillarService pillarService;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private AlertService alertService;

    @Autowired
    private FeedbackService feedbackService;

    private String currentUserEmail() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "You must log in first."
            );
        }

        return authentication.getName();
    }

    private List<Feedback> currentUserFeedback() {
        return feedbackRepository.findByClientEmail(currentUserEmail());
    }
    private LocalDate getFeedbackDate(Feedback feedback) {

    // Prefer the original date supplied in the uploaded CSV.
    if (feedback.getDate() != null && !feedback.getDate().isBlank()) {
        try {
            return LocalDate.parse(feedback.getDate().trim());
        } catch (Exception ignored) {
            // If CSV date is invalid, use the saved timestamp below.
        }
    }

    // Fallback for manually submitted feedback or old records without CSV date.
    if (feedback.getCreatedAt() != null) {
        return feedback.getCreatedAt()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    return null;
}


    private boolean isWithinRange(
            Feedback feedback,
            String startDateStr,
            String endDateStr
    ) {
        if (startDateStr == null || endDateStr == null
                || startDateStr.isBlank() || endDateStr.isBlank()) {
            return true;
        }

        try {
            LocalDate start = LocalDate.parse(startDateStr);
            LocalDate end = LocalDate.parse(endDateStr);

            ObjectId mongoId = new ObjectId(feedback.getId());

            LocalDate feedbackDate = mongoId.getDate()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            return !feedbackDate.isBefore(start)
                    && !feedbackDate.isAfter(end);

        } catch (Exception exception) {
            return true;
        }
    }

    @GetMapping("/dashboard/stats")
    public Map<String, Object> getStats(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        List<Feedback> filteredFeedback = currentUserFeedback().stream()
                .filter(feedback ->
                        isWithinRange(feedback, startDate, endDate)
                )
                .toList();

        long positiveCount = filteredFeedback.stream()
                .filter(feedback ->
                        "Positive".equalsIgnoreCase(feedback.getSentiment())
                )
                .count();

        long negativeCount = filteredFeedback.stream()
                .filter(feedback ->
                        "Negative".equalsIgnoreCase(feedback.getSentiment())
                )
                .count();

        long neutralCount = filteredFeedback.stream()
                .filter(feedback ->
                        "Neutral".equalsIgnoreCase(feedback.getSentiment())
                )
                .count();

        double negativePercentage = filteredFeedback.isEmpty()
                ? 0.0
                : (negativeCount * 100.0) / filteredFeedback.size();

        alertService.evaluateAlert(negativePercentage);

        Map<String, Object> stats = new HashMap<>();
        stats.put("status", "success");
        stats.put("total", filteredFeedback.size());
        stats.put("positive", positiveCount);
        stats.put("negative", negativeCount);
        stats.put("neutral", neutralCount);
        stats.put("negativePercentage", negativePercentage);

        return stats;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadCsv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false, defaultValue = "General")
            String industry
    ) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please select a CSV file."));
        }

        if (file.getSize() > 50L * 1024 * 1024) {
            return ResponseEntity.status(413)
                    .body(Map.of(
                            "message",
                            "File is too large. Maximum allowed size is 50 MB."
                    ));
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null
                || !originalFilename.toLowerCase().endsWith(".csv")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Only CSV files are allowed."));
        }

        try (
                Reader reader = new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8
                );

                CSVParser csvParser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {
            Map<String, String> normalizedHeaders = new HashMap<>();

            for (String header : csvParser.getHeaderMap().keySet()) {
                normalizedHeaders.put(
                        header.toLowerCase().trim(),
                        header
                );
            }

            String feedbackColumn = normalizedHeaders.get("feedback");

            if (feedbackColumn == null) {
                feedbackColumn = normalizedHeaders.get("review");
            }

            if (feedbackColumn == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message",
                        "CSV must contain a column named 'feedback' or 'review'."
                ));
            }

            String sourceColumn = normalizedHeaders.get("source");
            String dateColumn = normalizedHeaders.get("date");

            List<FeedbackInput> feedbackInputs = new ArrayList<>();

            for (CSVRecord record : csvParser) {
                String feedbackText = record.get(feedbackColumn).trim();

                if (feedbackText.length() < 3) {
                    continue;
                }

                String source = sourceColumn != null
                        ? record.get(sourceColumn).trim()
                        : "csv_upload";

                String date = dateColumn != null
                        ? record.get(dateColumn).trim()
                        : null;

                feedbackInputs.add(new FeedbackInput(
                        feedbackText,
                        source,
                        date,
                        industry
                ));
            }

            if (feedbackInputs.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message",
                        "No valid feedback rows were found in this CSV."
                ));
            }

            List<Feedback> savedFeedback =
                    feedbackService.processAndSaveFeedback(
                            feedbackInputs,
                            currentUserEmail()
                    );

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "processedCount", savedFeedback.size(),
                    "message",
                    savedFeedback.size()
                            + " feedback records processed successfully."
            ));

        } catch (Exception exception) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message",
                    "Could not process CSV: " + exception.getMessage()
            ));
        }
    }

    @GetMapping("/dashboard/recent")
    public List<Feedback> getRecentFeedback(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        return feedbackRepository
                .findByClientEmailOrderByCreatedAtDesc(currentUserEmail())
                .stream()
                .filter(feedback ->
                        isWithinRange(feedback, startDate, endDate)
                )
                .limit(10)
                .toList();
    }

   @GetMapping("/dashboard/trends")
public Map<String, Object> getTrends(
        @RequestParam(required = false) String startDate,
        @RequestParam(required = false) String endDate
) {
    Map<String, Object> response = new HashMap<>();
    Map<LocalDate, int[]> dailyCounts = new LinkedHashMap<>();

    List<Feedback> allFeedback = currentUserFeedback();

    LocalDate start;
    LocalDate end;

    if (startDate != null && endDate != null
            && !startDate.isBlank() && !endDate.isBlank()) {

        start = LocalDate.parse(startDate);
        end = LocalDate.parse(endDate);

    } else {
        end = LocalDate.now();
        LocalDate oldestRecordDate = end;

        for (Feedback feedback : allFeedback) {
            LocalDate feedbackDate = getFeedbackDate(feedback);

            if (feedbackDate != null
                    && feedbackDate.isBefore(oldestRecordDate)) {
                oldestRecordDate = feedbackDate;
            }
        }

        start = oldestRecordDate.equals(end)
                ? end.minusDays(6)
                : oldestRecordDate;
    }

    for (LocalDate date = start;
         !date.isAfter(end);
         date = date.plusDays(1)) {

        dailyCounts.put(date, new int[]{0, 0, 0});
    }

    for (Feedback feedback : allFeedback) {
        LocalDate feedbackDate = getFeedbackDate(feedback);

        if (feedbackDate == null
                || !dailyCounts.containsKey(feedbackDate)) {
            continue;
        }

        int[] counts = dailyCounts.get(feedbackDate);

        if ("Positive".equalsIgnoreCase(feedback.getSentiment())) {
            counts[0]++;
        } else if ("Negative".equalsIgnoreCase(feedback.getSentiment())) {
            counts[1]++;
        } else if ("Neutral".equalsIgnoreCase(feedback.getSentiment())) {
            counts[2]++;
        }
    }

    List<String> labels = new ArrayList<>();
    List<Integer> positive = new ArrayList<>();
    List<Integer> negative = new ArrayList<>();
    List<Integer> neutral = new ArrayList<>();

    for (Map.Entry<LocalDate, int[]> entry : dailyCounts.entrySet()) {
        labels.add(entry.getKey().toString());

        int[] counts = entry.getValue();
        positive.add(counts[0]);
        negative.add(counts[1]);
        neutral.add(counts[2]);
    }

    response.put("labels", labels);
    response.put("positive", positive);
    response.put("negative", negative);
    response.put("neutral", neutral);

    return response;
}

    @GetMapping("/dashboard/keywords")
    public Map<String, Integer> getTopKeywords(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        List<Feedback> filteredFeedback = currentUserFeedback().stream()
                .filter(feedback ->
                        isWithinRange(feedback, startDate, endDate)
                )
                .toList();

        Map<String, Integer> keywordCounts = new HashMap<>();

        for (Feedback feedback : filteredFeedback) {
            if (feedback.getKeywords() == null) {
                continue;
            }

            for (String keyword : feedback.getKeywords()) {
                String cleanKeyword = keyword.toLowerCase().trim();

                keywordCounts.put(
                        cleanKeyword,
                        keywordCounts.getOrDefault(cleanKeyword, 0) + 1
                );
            }
        }

        return keywordCounts.entrySet().stream()
                .sorted(
                        Map.Entry.<String, Integer>comparingByValue()
                                .reversed()
                )
                .limit(10)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    @GetMapping("/profile")
    public String profile() {
        return "JWT Authentication Successful";
    }

    @PostMapping("/client/feedback")
    public Feedback submitFeedback(
            @RequestBody FeedbackRequest request
    ) {
        return feedbackService.submitFeedback(
                request.getFeedbackText(),
                request.getSource(),
                currentUserEmail()
        );
    }

    @GetMapping("/client/test")
    public String test() {
        return "CLIENT API WORKING";
    }

    @GetMapping("/dashboard/pillars")
    public Map<String, Double> getPillarScores(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String industry
    ) {
        List<Feedback> feedbackList = currentUserFeedback().stream()
                .filter(feedback ->
                        isWithinRange(feedback, startDate, endDate)
                )
                .filter(feedback ->
                        industry == null
                                || industry.isBlank()
                                || "All".equalsIgnoreCase(industry)
                                || industry.equalsIgnoreCase(
                                        feedback.getIndustry()
                                )
                )
                .toList();

        return pillarService.calculatePillarScores(feedbackList);
    }

    @GetMapping("/dashboard/feedback")
    public Page<Feedback> getPaginatedFeedback(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String sentiment,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        if (size < 1 || size > 100) {
            throw new RuntimeException(
                    "Page size must be between 1 and 100."
            );
        }

        List<String> allowedSortFields = List.of(
                "createdAt",
                "sentiment",
                "confidenceScore"
        );

        if (!allowedSortFields.contains(sortBy)) {
            sortBy = "createdAt";
        }

        Sort.Direction sortDirection =
                "asc".equalsIgnoreCase(direction)
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        List<Criteria> criteriaList = new ArrayList<>();

        // The key data-isolation filter.
        criteriaList.add(
                Criteria.where("clientEmail")
                        .is(currentUserEmail())
        );

        if (search != null && !search.isBlank()) {
            String safeSearch = Pattern.quote(search.trim());

            criteriaList.add(
                    Criteria.where("feedbackText")
                            .regex(safeSearch, "i")
            );
        }

        if (sentiment != null && !sentiment.isBlank()) {
            criteriaList.add(
                    Criteria.where("sentiment")
                            .is(sentiment)
            );
        }

        if (startDate != null && !startDate.isBlank()
                && endDate != null && !endDate.isBlank()) {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate).plusDays(1);

            Date startDateValue = Date.from(
                    start.atStartOfDay(ZoneId.systemDefault()).toInstant()
            );

            Date endDateValue = Date.from(
                    end.atStartOfDay(ZoneId.systemDefault()).toInstant()
            );

            criteriaList.add(
                    Criteria.where("createdAt")
                            .gte(startDateValue)
                            .lt(endDateValue)
            );
        }

        Query query = new Query();
        query.addCriteria(
                new Criteria().andOperator(
                        criteriaList.toArray(new Criteria[0])
                )
        );

        long totalRecords = mongoTemplate.count(query, Feedback.class);

        query.with(pageable);

        List<Feedback> feedbackList = mongoTemplate.find(
                query,
                Feedback.class
        );

        return new PageImpl<>(
                feedbackList,
                pageable,
                totalRecords
        );
    }
    @DeleteMapping("/dashboard/feedback")
public ResponseEntity<Map<String, Object>> clearMyFeedback() {
    String clientEmail = currentUserEmail();

    long deletedCount =
            feedbackRepository.countByClientEmail(clientEmail);

    feedbackRepository.deleteByClientEmail(clientEmail);

    return ResponseEntity.ok(Map.of(
            "status", "success",
            "deletedCount", deletedCount,
            "message",
            deletedCount + " feedback records were removed."
    ));
}
}