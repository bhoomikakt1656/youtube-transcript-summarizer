package com.example.youtubesummarizer.service;

public class TranscriptUnavailableException extends RuntimeException {
    public TranscriptUnavailableException(String message) {
        super(message);
    }

    public TranscriptUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
