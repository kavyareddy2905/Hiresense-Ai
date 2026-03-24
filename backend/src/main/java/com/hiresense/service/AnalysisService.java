package com.hiresense.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hiresense.dto.JobDescriptionRequest;
import com.hiresense.model.AnalysisResult;
import com.hiresense.repo.AnalysisResultRepository;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class AnalysisService {
    private final OllamaService ollamaService;
    private final AnalysisResultRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AnalysisService(OllamaService ollamaService, AnalysisResultRepository repository) {
        this.ollamaService = ollamaService;
        this.repository = repository;
    }

    public CompletableFuture<AnalysisResult> analyze(JobDescriptionRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            String raw = ollamaService.extractFromJobDescription(request.getJobDescription());
            String mustHave = "[]";
            String niceToHave = "[]";
            String questions = "[]";
            try {
                JsonNode node = objectMapper.readTree(raw);
                mustHave = node.path("must_have_skills").toString();
                niceToHave = node.path("nice_to_have_skills").toString();
                questions = node.path("interview_questions").toString();
            } catch (Exception ignored) {
            }
            AnalysisResult result = new AnalysisResult(request.getJobDescription(), mustHave, niceToHave, questions);
            return repository.save(result);
        });
    }
}
