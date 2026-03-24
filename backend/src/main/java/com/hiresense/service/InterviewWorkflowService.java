package com.hiresense.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class InterviewWorkflowService {
    private final OllamaService ollamaService;

    public InterviewWorkflowService(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    public List<String> generateQuestions(String jobDescription) {
        try {
            String prompt = "You are an expert interviewer. Given this JD, return exactly 5 concise technical interview questions in JSON array format. JD:\n" + jobDescription;
            String response = ollamaService.callForText(prompt);
            if (response == null || response.isBlank()) {
                return getFallbackQuestions();
            }
            String normalized = response.trim();
            if (normalized.startsWith("[")) {
                normalized = normalized.replaceAll("\\\\n", " ");
                normalized = normalized.replaceAll("[\\[\\]\\\"]", " ");
            }
            List<String> questions = new ArrayList<>();
            String[] lines = normalized.split("\\r?\\n");
            for (String line : lines) {
                String cleaned = line.trim().replaceAll("^[0-9]+[\\)\\.\\s]*", "");
                if (!cleaned.isBlank()) {
                    questions.add(cleaned);
                }
                if (questions.size() >= 5) break;
            }
            if (questions.isEmpty()) return getFallbackQuestions();
            return questions;
        } catch (Exception e) {
            return getFallbackQuestions();
        }
    }

    private List<String> getFallbackQuestions() {
        List<String> list = new ArrayList<>();
        list.add("Explain dependency injection in Spring Boot.");
        list.add("How do you model relational data in a PostgreSQL schema?");
        list.add("What is the difference between a thread and a process?");
        list.add("Describe how you secure APIs with JWT tokens.");
        list.add("Explain how to debug a failing Java unit test.");
        return list;
    }
}
