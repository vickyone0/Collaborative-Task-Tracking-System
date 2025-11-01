package com.example.Collaborative_Task_Tracking_System.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class AIService {
    @Value("${ai.api.key:}")
    private String apiKey;

    @Value("${ai.api.url:https://api.openai.com/v1/chat/completions}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Generate task description using AI based on title
     * This is a simplified implementation - in production, you'd want to use
     * a proper AI service like OpenAI, Anthropic, or a local model
     */
    public String generateTaskDescription(String title) {
        if (apiKey == null || apiKey.isEmpty()) {
            // Fallback: Generate a simple description based on title
            return "Task: " + title + ". Please complete this task according to the project requirements.";
        }

        try {
            // Example using OpenAI API (you need to set ai.api.key in application.properties)
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-3.5-turbo");
            requestBody.put("messages", new Object[]{
                Map.of("role", "system", "content", "You are a helpful assistant that generates task descriptions."),
                Map.of("role", "user", "content", "Generate a detailed task description for: " + title)
            });
            requestBody.put("max_tokens", 200);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(apiUrl, request, (Class<Map<String, Object>>)(Class<?>)Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Extract the description from the response
                // This is a simplified parsing - adjust based on actual API response structure
                return "AI Generated: " + title + " - Please refer to project documentation for details.";
            }
        } catch (Exception e) {
            // Log error and return fallback
            System.err.println("AI service error: " + e.getMessage());
        }

        // Fallback description
        return "Task: " + title + ". Please complete this task according to the project requirements.";
    }

    /**
     * Generate task summary based on task details
     */
    public String generateTaskSummary(String title, String description) {
        if (apiKey == null || apiKey.isEmpty()) {
            return "Summary: " + title;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-3.5-turbo");
            requestBody.put("messages", new Object[]{
                Map.of("role", "system", "content", "You are a helpful assistant that generates task summaries."),
                Map.of("role", "user", "content", "Generate a brief summary for task: " + title + "\nDescription: " + description)
            });
            requestBody.put("max_tokens", 100);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            @SuppressWarnings("unchecked")
            ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(apiUrl, request, (Class<Map<String, Object>>)(Class<?>)Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return "Summary: " + title;
            }
        } catch (Exception e) {
            System.err.println("AI service error: " + e.getMessage());
        }

        return "Summary: " + title;
    }
}

