package com.sentiment.dashboard.controller;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import com.sentiment.dashboard.model.Feedback;
import com.sentiment.dashboard.repository.FeedbackRepository;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final FeedbackRepository feedbackRepository;

    public ExportController(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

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

    private List<Feedback> getFilteredFeedback(
            String sentiment,
            String startDate,
            String endDate
    ) {
        return feedbackRepository
                .findByClientEmail(currentUserEmail())
                .stream()
                .filter(feedback ->
                        sentiment == null
                                || sentiment.isBlank()
                                || feedback.getSentiment()
                                        .equalsIgnoreCase(sentiment)
                )
                .filter(feedback ->
                        isWithinDateRange(
                                feedback.getCreatedAt(),
                                startDate,
                                endDate
                        )
                )
                .toList();
    }

    private boolean isWithinDateRange(
            Date createdAt,
            String startDate,
            String endDate
    ) {
        if (startDate == null || startDate.isBlank()
                || endDate == null || endDate.isBlank()) {
            return true;
        }

        if (createdAt == null) {
            return false;
        }

        LocalDate feedbackDate = createdAt.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        return !feedbackDate.isBefore(start)
                && !feedbackDate.isAfter(end);
    }

    @GetMapping("/csv")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) throws Exception {
        List<Feedback> feedbackList = getFilteredFeedback(
                sentiment,
                startDate,
                endDate
        );

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        try (
                OutputStreamWriter writer = new OutputStreamWriter(
                        outputStream,
                        StandardCharsets.UTF_8
                );

                CSVPrinter csvPrinter = new CSVPrinter(
                        writer,
                        CSVFormat.DEFAULT.builder()
                                .setHeader(
                                        "ID",
                                        "Feedback Text",
                                        "Sentiment",
                                        "Confidence Score",
                                        "Keywords",
                                        "Source",
                                        "Date",
                                        "Created At"
                                )
                                .build()
                )
        ) {
            for (Feedback feedback : feedbackList) {
                String keywords = feedback.getKeywords() == null
                        ? ""
                        : String.join(", ", feedback.getKeywords());

                csvPrinter.printRecord(
                        feedback.getId(),
                        feedback.getFeedbackText(),
                        feedback.getSentiment(),
                        feedback.getConfidenceScore(),
                        keywords,
                        feedback.getSource(),
                        feedback.getDate(),
                        feedback.getCreatedAt()
                );
            }
        }

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=sentiment_export_"
                                + timestamp
                                + ".csv"
                )
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(outputStream.toByteArray());
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        List<Feedback> feedbackList = getFilteredFeedback(
                sentiment,
                startDate,
                endDate
        );

        long positive = feedbackList.stream()
                .filter(feedback ->
                        "Positive".equalsIgnoreCase(
                                feedback.getSentiment()
                        )
                )
                .count();

        long negative = feedbackList.stream()
                .filter(feedback ->
                        "Negative".equalsIgnoreCase(
                                feedback.getSentiment()
                        )
                )
                .count();

        long neutral = feedbackList.stream()
                .filter(feedback ->
                        "Neutral".equalsIgnoreCase(
                                feedback.getSentiment()
                        )
                )
                .count();

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document = new Document();

        try {
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD,
                    18
            );

            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA,
                    11
            );

            document.add(new Paragraph(
                    "Real-Time Sentiment Analysis Report",
                    titleFont
            ));

            document.add(new Paragraph(
                    "Generated: " + LocalDateTime.now(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Total Feedback: " + feedbackList.size(),
                    normalFont
            ));

            document.add(new Paragraph(
                    "Positive: " + positive
                            + " | Negative: " + negative
                            + " | Neutral: " + neutral,
                    normalFont
            ));

            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);

            table.addCell("Feedback");
            table.addCell("Sentiment");
            table.addCell("Confidence");

            for (Feedback feedback : feedbackList) {
                table.addCell(
                        feedback.getFeedbackText() == null
                                ? ""
                                : feedback.getFeedbackText()
                );

                table.addCell(
                        feedback.getSentiment() == null
                                ? ""
                                : feedback.getSentiment()
                );

                table.addCell(
                        feedback.getConfidenceScore() == null
                                ? ""
                                : String.format(
                                        "%.2f%%",
                                        feedback.getConfidenceScore() * 100
                                )
                );
            }

            document.add(table);
            document.close();

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Could not generate PDF: "
                            + exception.getMessage()
            );
        }

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=sentiment_report_"
                                + timestamp
                                + ".pdf"
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(outputStream.toByteArray());
    }
}