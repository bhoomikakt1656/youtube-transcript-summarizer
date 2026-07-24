package com.example.youtubesummarizer.dto;

public class SummaryResult {

    private String originalLanguage;
    private String translatedTranscript;
    private String summary;
    private String keyPoints;
    private String conclusion;

    public SummaryResult() {
    }

    public SummaryResult(String originalLanguage,
                         String translatedTranscript,
                         String summary,
                         String keyPoints,
                         String conclusion) {
        this.originalLanguage = originalLanguage;
        this.translatedTranscript = translatedTranscript;
        this.summary = summary;
        this.keyPoints = keyPoints;
        this.conclusion = conclusion;
    }

    public String getOriginalLanguage() {
        return originalLanguage;
    }

    public void setOriginalLanguage(String originalLanguage) {
        this.originalLanguage = originalLanguage;
    }

    public String getTranslatedTranscript() {
        return translatedTranscript;
    }

    public void setTranslatedTranscript(String translatedTranscript) {
        this.translatedTranscript = translatedTranscript;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(String keyPoints) {
        this.keyPoints = keyPoints;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }
}