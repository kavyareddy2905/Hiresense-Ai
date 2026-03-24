package com.hiresense.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OllamaService {
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String OLLAMA_API = "http://localhost:11434/api/generate";

    /**
     * Call Ollama API to generate text for a given prompt
     */
    public String generateWithOllama(String prompt) {
        try {
            ObjectNode req = objectMapper.createObjectNode();
            req.put("model", "llama3");
            req.put("prompt", prompt);
            req.put("stream", false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(req), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(OLLAMA_API, request, String.class);
            
            if (response.getBody() == null) return "";
            
            // Parse Ollama response which contains a "response" field
            try {
                JsonNode node = objectMapper.readTree(response.getBody());
                if (node.has("response")) {
                    return node.get("response").asText();
                }
            } catch (Exception e) {
                return response.getBody();
            }
            return response.getBody();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Extract skills from job description and return as JSON
     */
    public String extractSkillsFromJobDescription(String jobDescription) {
        try {
            String prompt = "Analyze this job description and extract the top 3 most important technical skills. Return ONLY a JSON object with 'skills' as an array of 3 strings. Job Description: " + jobDescription;
            String response = generateWithOllama(prompt);
            
            if (response == null || response.isBlank()) {
                return "{\"skills\":[\"Java\",\"Spring Boot\",\"SQL\"]}";
            }
            
            // Try to extract JSON object from response
            int start = response.indexOf('{');
            int end = response.lastIndexOf('}');
            if (start >= 0 && end > start) {
                String jsonStr = response.substring(start, end + 1);
                JsonNode parsed = objectMapper.readTree(jsonStr);
                if (parsed.has("skills")) {
                    return jsonStr;
                }
            }
            
            return "{\"skills\":[\"Java\",\"Spring Boot\",\"SQL\"]}";
        } catch (Exception e) {
            return "{\"skills\":[\"Java\",\"Spring Boot\",\"SQL\"]}";
        }
    }

    /**
     * Generate 5 tough technical interview questions based on job description
     */
    public String generateInterviewQuestions(String jobDescription) {
        try {
            String prompt = "Act as a Senior Technical Interviewer. Analyze this Job Description: " + jobDescription + ". Extract the top 3 skills and generate 5 tough technical interview questions relevant to those skills. Return the response strictly as a JSON object with 'skills' as an array and 'questions' as an array of 5 strings. Example format: {\"skills\":[\"Java\",\"Spring\",\"SQL\"],\"questions\":[\"Q1\",\"Q2\",\"Q3\",\"Q4\",\"Q5\"]}";
            String response = generateWithOllama(prompt);
            
            if (response == null || response.isBlank()) {
                return getFallbackResponse();
            }
            
            // Try to extract JSON object from response
            int start = response.indexOf('{');
            int end = response.lastIndexOf('}');
            if (start >= 0 && end > start) {
                String jsonStr = response.substring(start, end + 1);
                JsonNode parsed = objectMapper.readTree(jsonStr);
                if (parsed.has("questions") && parsed.has("skills")) {
                    return jsonStr;
                }
            }
            
            return getFallbackResponse();
        } catch (Exception e) {
            return getFallbackResponse();
        }
    }

    private String getFallbackResponse() {
        try {
            ObjectNode response = objectMapper.createObjectNode();
            response.putArray("skills").add("Java").add("Spring Boot").add("SQL");
            response.putArray("questions")
                .add("Explain the concept of dependency injection in Spring and how @Autowired works.")
                .add("Design a database schema for a multi-tenant SaaS application. What are the trade-offs?")
                .add("How would you implement pagination for a large dataset efficiently using SQL and Java?")
                .add("Describe the difference between optimistic and pessimistic locking in database transactions.")
                .add("How do you handle distributed transactions across multiple microservices?");
            return objectMapper.writeValueAsString(response);
        } catch (Exception e) {
            return "{\"skills\":[\"Java\",\"Spring Boot\",\"SQL\"],\"questions\":[\"What is OOP?\",\"Explain MVC?\",\"What is REST?\",\"How do transactions work?\",\"What is caching?\"]}";
        }
    }

    // Keep old methods for backward compatibility
    public String callForText(String prompt) {
        return generateWithOllama(prompt);
    }

    public String extractFromJobDescription(String jobDescription) {
        return generateInterviewQuestions(jobDescription);
    }
}
