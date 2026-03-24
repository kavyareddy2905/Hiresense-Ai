package com.hiresense.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ScoringWorkflowService {

    public int scoreAnswers(Map<String, String> answers) {
        if (answers == null || answers.isEmpty()) return 0;
        int total = 0;
        for (String answer : answers.values()) {
            if (answer == null || answer.isBlank()) continue;
            String trimmed = answer.trim();
            int score = Math.min(20, Math.max(2, trimmed.length() / 20));
            total += score;
        }
        int max = answers.size() * 20;
        if (max == 0) return 0;
        return Math.min(100, total);
    }

    public String getFeedback(int score) {
        if (score >= 90) return "Great! Your answers are strong and focused for the role.";
        if (score >= 70) return "Good performance. Add more detail to make your answers stand out.";
        if (score >= 50) return "Fair results. Focus on key technical concepts and structured responses.";
        return "Needs improvement. Spend time preparing core concepts and coding principles.";
    }
}
