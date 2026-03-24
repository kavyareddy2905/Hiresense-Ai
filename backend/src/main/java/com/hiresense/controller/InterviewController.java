package com.hiresense.controller;

import com.hiresense.dto.InterviewRequest;
import com.hiresense.dto.InterviewResponse;
import com.hiresense.dto.ScoreRequest;
import com.hiresense.dto.ScoreResponse;
import com.hiresense.service.InterviewWorkflowService;
import com.hiresense.service.OllamaService;
import com.hiresense.service.ScoringWorkflowService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interview")
@CrossOrigin(origins = "*")
public class InterviewController {
    private final InterviewWorkflowService interviewWorkflowService;
    private final ScoringWorkflowService scoringWorkflowService;
    private final OllamaService ollamaService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public InterviewController(InterviewWorkflowService interviewWorkflowService, ScoringWorkflowService scoringWorkflowService, OllamaService ollamaService) {
        this.interviewWorkflowService = interviewWorkflowService;
        this.scoringWorkflowService = scoringWorkflowService;
        this.ollamaService = ollamaService;
    }

    /**
     * Generate interview questions and extract skills from job description
     * This is the main "Neural Link" endpoint
     */
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateInterviewWithSkills(@RequestBody InterviewRequest request) {
        try {
            String jobDescription = request.getJobDescription();
            if (jobDescription == null || jobDescription.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Job description is required"));
            }

            // Call Ollama to generate questions and extract skills
            String ollamaResponse = ollamaService.generateInterviewQuestions(jobDescription);
            
            // Parse the response
            JsonNode responseNode = objectMapper.readTree(ollamaResponse);
            
            Map<String, Object> result = new HashMap<>();
            result.put("jobDescription", jobDescription);
            result.put("skills", objectMapper.convertValue(responseNode.get("skills"), List.class));
            result.put("questions", objectMapper.convertValue(responseNode.get("questions"), List.class));
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Return fallback response
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("error", "Service error: " + e.getMessage());
            fallback.put("skills", List.of("Java", "Spring Boot", "SQL"));
            fallback.put("questions", List.of(
                "Explain the concept of dependency injection in Spring and how @Autowired works.",
                "Design a database schema for a multi-tenant SaaS application. What are the trade-offs?",
                "How would you implement pagination for a large dataset efficiently using SQL and Java?",
                "Describe the difference between optimistic and pessimistic locking in database transactions.",
                "How do you handle distributed transactions across multiple microservices?"
            ));
            return ResponseEntity.ok(fallback);
        }
    }

    @PostMapping("/questions")
    public ResponseEntity<InterviewResponse> generateQuestions(@RequestBody InterviewRequest request) {
        List<String> questions = interviewWorkflowService.generateQuestions(request.getJobDescription());
        return ResponseEntity.ok(new InterviewResponse(request.getJobDescription(), questions));
    }

    @PostMapping("/score")
    public ResponseEntity<ScoreResponse> score(@RequestBody ScoreRequest request) {
        int score = scoringWorkflowService.scoreAnswers(request.getAnswers());
        String feedback = scoringWorkflowService.getFeedback(score);
        return ResponseEntity.ok(new ScoreResponse(score, feedback));
    }
}
