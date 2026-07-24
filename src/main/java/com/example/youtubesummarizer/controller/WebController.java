package com.example.youtubesummarizer.controller;

import com.example.youtubesummarizer.dto.SummaryResult;
import com.example.youtubesummarizer.dto.TranscriptResult;
import com.example.youtubesummarizer.service.SummarizationService;
import com.example.youtubesummarizer.service.TranscriptService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebController {

    private final TranscriptService transcriptService;
    private final SummarizationService summarizationService;

    public WebController(TranscriptService transcriptService,
                         SummarizationService summarizationService) {

        this.transcriptService = transcriptService;
        this.summarizationService = summarizationService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/process")
    public String process(@RequestParam String youtubeUrl,
                          @RequestParam String action,
                          @RequestParam(defaultValue = "English") String language,
                          Model model) {

        model.addAttribute("youtubeUrl", youtubeUrl);
        model.addAttribute("action", action);
        model.addAttribute("language", language);

        try {

            TranscriptResult result = transcriptService.getTranscript(youtubeUrl);

            model.addAttribute("videoId", result.videoId());

            // Original transcript
            model.addAttribute("segments", result.segments());

            if ("summarize".equals(action)) {

                SummaryResult summaryResult =
                        summarizationService.summarize(
                                result.fullText(),
                                language
                        );

                model.addAttribute("summaryResult", summaryResult);
            }

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return "result";
    }
}