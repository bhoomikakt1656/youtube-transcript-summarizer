package com.example.youtubesummarizer.service;

import com.example.youtubesummarizer.dto.TranscriptResult;
import com.example.youtubesummarizer.dto.TranscriptSegment;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TranscriptService {

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/|v/)|youtu\\.be/)([a-zA-Z0-9_-]{11})"
    );

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String extractVideoId(String url) {

        if (url == null || url.isBlank()) {
            throw new TranscriptUnavailableException("Please enter a YouTube URL.");
        }

        Matcher matcher = VIDEO_ID_PATTERN.matcher(url);

        if (matcher.find()) {
            return matcher.group(1);
        }

        if (url.trim().matches("[a-zA-Z0-9_-]{11}")) {
            return url.trim();
        }

        throw new TranscriptUnavailableException("Invalid YouTube URL.");
    }

    public TranscriptResult getTranscript(String youtubeUrl) {

        String videoId = extractVideoId(youtubeUrl);

        try {

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "python",
                    "transcript.py",
                    videoId
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            String json = new String(
                    process.getInputStream().readAllBytes(),
                    java.nio.charset.StandardCharsets.UTF_8
            );

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new TranscriptUnavailableException("Python script failed.");
            }

            JsonNode root = objectMapper.readTree(json);

            if (root.has("error")) {
                throw new TranscriptUnavailableException(root.get("error").asText());
            }

            List<TranscriptSegment> segments = new ArrayList<>();

            StringBuilder fullText = new StringBuilder();

            for (JsonNode node : root) {

                double start = node.get("start").asDouble();

                String text = node.get("text").asText();

                segments.add(new TranscriptSegment(start, text));

                fullText.append(text).append(" ");

            }

            return new TranscriptResult(
                    videoId,
                    segments,
                    fullText.toString()
            );

        } catch (IOException e) {

            throw new TranscriptUnavailableException(
                    "Unable to run Python. Make sure Python is installed.",
                    e
            );

        } catch (Exception e) {

            throw new TranscriptUnavailableException(
                    e.getMessage(),
                    e
            );

        }

    }

}