package com.example.youtubesummarizer.dto;

import java.util.List;

public record TranscriptResult(String videoId, List<TranscriptSegment> segments, String fullText) {
}
