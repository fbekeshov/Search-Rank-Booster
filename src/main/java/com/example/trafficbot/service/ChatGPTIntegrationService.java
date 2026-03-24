package com.example.trafficbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ChatGPTIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(ChatGPTIntegrationService.class);

    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.model:gpt-4.1}")
    private String model;

    private final RestTemplate restTemplate;

    public ChatGPTIntegrationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ChatGPTQueryResult queryChatGPTWithSearch(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OpenAI API key is missing. Set openai.api-key.");
        }
        try {
            String url = "https://api.openai.com/v1/responses";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", 0.2);
            requestBody.put("max_output_tokens", 2000);
            requestBody.put("tool_choice", "auto");
            requestBody.put("tools", List.of(Map.of("type", "web_search")));

            List<Map<String, Object>> input = new ArrayList<>();
            input.add(Map.of(
                    "role", "system",
                    "content", List.of(Map.of(
                            "type", "input_text",
                            "text", "You are a helpful assistant. Use web search for current information and include sources or URLs when available."
                    ))
            ));
            input.add(Map.of(
                    "role", "user",
                    "content", List.of(Map.of("type", "input_text", "text", prompt))
            ));
            requestBody.put("input", input);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);
            String content = extractOutputText(response);

            if (content != null && !content.isBlank()) {
                log.info("OpenAI response with web search received for prompt: {}", prompt.substring(0, Math.min(50, prompt.length())));

                ChatGPTQueryResult result = new ChatGPTQueryResult();
                result.setResponseContent(content);
                result.setSourcesUsed(extractSourcesFromOpenAI(response, content));
                result.setModel(model + " (OpenAI web search)");
                result.setPrompt(prompt);
                result.setTimestamp(System.currentTimeMillis());

                return result;
            }

            log.warn("Empty response from OpenAI");
            throw new RuntimeException("Empty response from OpenAI web search");

        } catch (Exception e) {
            log.error("Error querying OpenAI web search: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to query OpenAI web search: " + e.getMessage());
        }
    }

    private String extractOutputText(Map<String, Object> response) {
        if (response == null) {
            return null;
        }

        Object outputText = response.get("output_text");
        if (outputText instanceof String) {
            String text = ((String) outputText).trim();
            if (!text.isEmpty()) {
                return text;
            }
        }

        Object output = response.get("output");
        if (!(output instanceof List<?>)) {
            return null;
        }

        for (Object outputItem : (List<?>) output) {
            if (!(outputItem instanceof Map<?, ?>)) {
                continue;
            }
            Map<?, ?> outputMap = (Map<?, ?>) outputItem;
            Object content = outputMap.get("content");
            if (!(content instanceof List<?>)) {
                continue;
            }
            for (Object contentItem : (List<?>) content) {
                if (!(contentItem instanceof Map<?, ?>)) {
                    continue;
                }
                Map<?, ?> contentMap = (Map<?, ?>) contentItem;
                Object type = contentMap.get("type");
                if ("output_text".equals(type) || "text".equals(type)) {
                    Object text = contentMap.get("text");
                    if (text instanceof String && !((String) text).isBlank()) {
                        return (String) text;
                    }
                }
            }
        }

        return null;
    }

    private String extractSourcesFromOpenAI(Map<String, Object> response, String outputText) {
        LinkedHashSet<String> sources = new LinkedHashSet<>();

        if (response != null) {
            Object output = response.get("output");
            if (output instanceof List<?>) {
                for (Object outputItem : (List<?>) output) {
                    if (!(outputItem instanceof Map<?, ?>)) {
                        continue;
                    }
                    Map<?, ?> outputMap = (Map<?, ?>) outputItem;
                    Object content = outputMap.get("content");
                    if (!(content instanceof List<?>)) {
                        continue;
                    }
                    for (Object contentItem : (List<?>) content) {
                        if (!(contentItem instanceof Map<?, ?>)) {
                            continue;
                        }
                        Map<?, ?> contentMap = (Map<?, ?>) contentItem;
                        Object annotations = contentMap.get("annotations");
                        if (!(annotations instanceof List<?>)) {
                            continue;
                        }
                        for (Object annotationItem : (List<?>) annotations) {
                            if (!(annotationItem instanceof Map<?, ?>)) {
                                continue;
                            }
                            Map<?, ?> annotationMap = (Map<?, ?>) annotationItem;
                            Object url = annotationMap.get("url");
                            if (url != null) {
                                Object title = annotationMap.get("title");
                                String urlText = url.toString();
                                if (title != null && !title.toString().isBlank()) {
                                    sources.add(title + " - " + urlText);
                                } else {
                                    sources.add(urlText);
                                }
                            }
                        }
                    }
                }
            }
        }

        if (sources.isEmpty() && outputText != null) {
            String[] lines = outputText.split("\n");
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.contains("http://") || trimmed.contains("https://")) {
                    sources.add(trimmed);
                }
                if (sources.size() >= 10) {
                    break;
                }
            }
        }

        if (sources.isEmpty()) {
            sources.add("OpenAI web search");
            sources.add("Current online sources");
        }

        List<String> sourceList = new ArrayList<>(sources);
        if (sourceList.size() > 10) {
            sourceList = sourceList.subList(0, 10);
        }
        return String.join(" | ", sourceList);
    }

    // DTOs
    public static class ChatGPTQueryResult {
        private String responseContent;
        private String sourcesUsed;
        private String model;
        private String prompt;
        private long timestamp;

        public String getResponseContent() { return responseContent; }
        public void setResponseContent(String responseContent) { this.responseContent = responseContent; }

        public String getSourcesUsed() { return sourcesUsed; }
        public void setSourcesUsed(String sourcesUsed) { this.sourcesUsed = sourcesUsed; }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }

        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }

        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }

}
