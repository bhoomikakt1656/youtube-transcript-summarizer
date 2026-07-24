package com.example.youtubesummarizer.service;

import com.example.youtubesummarizer.dto.SummaryResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

@Service
public class SummarizationService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${summarizer.max-transcript-chars:15000}")
    private int maxTranscriptChars;

    public SummarizationService() {
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:11434")
                .build();
    }

    public SummaryResult summarize(String transcriptText, String language) {

        System.out.println("Selected Language = " + language);

        if (transcriptText == null || transcriptText.isBlank()) {
            throw new IllegalArgumentException("Transcript is empty.");
        }

        String truncated = transcriptText.length() > maxTranscriptChars
                ? transcriptText.substring(0, maxTranscriptChars)
                : transcriptText;

        String prompt = """
You are an expert translator and YouTube video summarizer.

The transcript below may be written in ANY language.

Your tasks are:

1. Detect the original language.

2. Translate EVERY sentence of the transcript into %s.
   - Do NOT summarize.
   - Do NOT skip any sentence.
   - Preserve the original order.
   - Translate the COMPLETE transcript.

3. Write a concise summary in %s.

4. Extract the important key points.

5. Write a short conclusion.

Return ONLY in this exact format.

Original Language:
<language>

Translated Transcript:
<complete translated transcript>

Summary:
<summary>

Key Points:
• point 1
• point 2
• point 3
• point 4

Conclusion:
<conclusion>

Transcript:

%s
""".formatted(language, language, truncated);

        Map<String, Object> requestBody = Map.of(
                "model", "llama3.2",
                "prompt", prompt,
                "stream", false
        );

        try {

            String response = webClient.post()
                    .uri("/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(Duration.ofMinutes(5));

            JsonNode root = objectMapper.readTree(response);

            String aiResponse = root.path("response").asText();

            System.out.println("========== OLLAMA RESPONSE ==========");
            System.out.println(aiResponse);
            System.out.println("=====================================");

            SummaryResult result = new SummaryResult();

            result.setOriginalLanguage(
                    extractSection(
                            aiResponse,
                            "Original Language:",
                            "Translated Transcript:"
                    )
            );

            result.setTranslatedTranscript(
                    extractSection(
                            aiResponse,
                            "Translated Transcript:",
                            "Summary:"
                    )
            );

            result.setSummary(
                    extractSection(
                            aiResponse,
                            "Summary:",
                            "Key Points:"
                    )
            );

            result.setKeyPoints(
                    extractSection(
                            aiResponse,
                            "Key Points:",
                            "Conclusion:"
                    )
            );

            result.setConclusion(
                    extractSection(
                            aiResponse,
                            "Conclusion:",
                            null
                    )
            );

            return result;

        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalStateException("Failed to summarize using Ollama.", e);
        }
    }

    private String extractSection(String text, String start, String end) {

        int startIndex = text.indexOf(start);

        if (startIndex == -1) {
            return "";
        }

        startIndex += start.length();

        int endIndex;

        if (end == null) {
            endIndex = text.length();
        } else {
            endIndex = text.indexOf(end, startIndex);

            if (endIndex == -1) {
                endIndex = text.length();
            }
        }

        return text.substring(startIndex, endIndex).trim();
    }
}