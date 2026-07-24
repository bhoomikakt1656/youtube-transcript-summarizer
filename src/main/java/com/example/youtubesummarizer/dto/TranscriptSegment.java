package com.example.youtubesummarizer.dto;

public record TranscriptSegment(double startSeconds, String text) {

    public String formattedTime() {
        int totalSeconds = (int) Math.floor(startSeconds);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
