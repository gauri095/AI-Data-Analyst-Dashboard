package com.gauri.demo.demo.service;

import com.gauri.demo.demo.model.dto.ColumnInfo;
import com.gauri.demo.demo.model.dto.QueryInterpretation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@Slf4j
public class AIAnalysisService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${claude.api.key}")
    private String apiKey;

    @Value("${claude.api.model:claude-sonnet-4-5}")
    private String model;

    // âœ… FIX 1: RestTemplate must be defined as a @Bean somewhere.
    // Add this to AppConfig.java:
    //   @Bean public RestTemplate restTemplate() { return new RestTemplate(); }
    // The constructor injection itself is correct â€” just the bean was missing.
    @Autowired
    public AIAnalysisService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    // â”€â”€â”€ Public API â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public QueryInterpretation interpretQuery(String userQuery, List<ColumnInfo> columns)
            throws Exception {

        log.info("Interpreting query: {}", userQuery);

        String columnContext = buildColumnContext(columns);
        String prompt        = buildInterpretationPrompt(userQuery, columnContext);
        String claudeResponse = callClaudeAPI(prompt);

        QueryInterpretation interpretation = parseClaudeResponse(claudeResponse);

        // âœ… FIX 2: removed hardcoded setConfidence(0.92) â€” was overwriting
        // whatever confidence Claude actually returned in its JSON response.
        // If Claude omits it, parseClaudeResponse already defaults it to 0.85.

        return interpretation;
    }

    public String generateSummary(QueryInterpretation interpretation,
                                   Map<String, Object> analysisResults) throws Exception {

        String prompt   = buildSummaryPrompt(interpretation, analysisResults);
        String response = callClaudeAPI(prompt).trim();

        // âœ… FIX 3: strip markdown code fences Claude sometimes wraps around output
        return response
                .replaceAll("(?s)```[a-z]*\\s*", "")
                .replaceAll("```", "")
                .trim();
    }

    // â”€â”€â”€ Prompt builders â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private String buildColumnContext(List<ColumnInfo> columns) {
        StringBuilder sb = new StringBuilder("Available columns in the dataset:\n");
        for (ColumnInfo col : columns) {
            sb.append(String.format("- %s (%s)", col.getName(), col.getType()));
            if (col.getSampleValue() != null) {
                sb.append(String.format(" [sample: %s]", col.getSampleValue()));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String buildInterpretationPrompt(String userQuery, String columnContext) {
        // âœ… FIX 4: removed **ONLY** markdown bold â€” Claude API receives plain
        // text; markdown formatting in prompts is ignored and adds noise
        return """
            You are a data analysis expert. A user has uploaded a CSV file and asked a question.

            %s

            User Query: "%s"

            Respond ONLY with valid JSON, no other text, no markdown:
            {
              "queryType": "aggregation|comparison|trend|distribution|filtering|ranking",
              "operation": "sum|avg|count|min|max|group_by|sort|filter",
              "targetColumns": ["col1"],
              "aggregateFunction": "SUM|AVG|COUNT|MIN|MAX",
              "groupByColumn": "column or null",
              "filterCondition": "description or null",
              "sortByColumn": "column or null",
              "confidence": 0.9,
              "alternativeInterpretations": ["alt1"]
            }
            """.formatted(columnContext, userQuery);
    }

    private String buildSummaryPrompt(QueryInterpretation interp,
                                       Map<String, Object> results) {
        Object value = results.getOrDefault("value",
                       results.getOrDefault("data", "N/A"));
        return """
            Generate a short business insight (2-3 sentences) based on this data analysis:

            Query type: %s
            Operation: %s
            Result: %s

            Be concise and actionable. No markdown, plain text only.
            """.formatted(interp.getQueryType(), interp.getOperation(), value);
    }

    // â”€â”€â”€ Claude API call â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private String callClaudeAPI(String prompt) {
        try {
            String url = "https://api.anthropic.com/v1/messages";

            // âœ… FIX 5: LinkedHashMap for consistent field order in logs/debug
            Map<String, Object> requestBody = new LinkedHashMap<>();
            requestBody.put("model",      model);
            requestBody.put("max_tokens", 1024);
            // âœ… FIX 6: removed "temperature" field â€” Claude /v1/messages does
            // not support it and returns HTTP 400 if it's present
            requestBody.put("messages",   List.of(Map.of(
                    "role",    "user",
                    "content", prompt
            )));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-api-key",          apiKey);
            headers.set("anthropic-version",   "2023-06-01");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            // âœ… FIX 7: null-check response body before parsing
            String body = response.getBody();
            if (body == null || body.isBlank()) {
                throw new RuntimeException("Claude API returned an empty response body");
            }

            JsonNode root = objectMapper.readTree(body);

            // âœ… FIX 8: guard against missing or empty content array
            JsonNode contentArray = root.path("content");
            if (!contentArray.isArray() || contentArray.isEmpty()) {
                log.error("Claude response has no content array: {}", body);
                throw new RuntimeException("Claude API response missing 'content' array");
            }

            String text = contentArray.get(0).path("text").asText(null);
            if (text == null || text.isBlank()) {
                throw new RuntimeException("Claude API response has empty text content");
            }

            log.debug("Claude response received ({} chars)", text.length());
            return text;

        } catch (HttpClientErrorException e) {
            // âœ… FIX 9: surface Claude's own error message (e.g. invalid param)
            log.error("Claude API HTTP error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException(
                    "Claude API error " + e.getStatusCode() + ": " + e.getResponseBodyAsString(), e);
        } catch (RuntimeException e) {
            throw e; // re-throw without wrapping again
        } catch (Exception e) {
            log.error("Claude API call failed", e);
            throw new RuntimeException("Failed to call Claude AI: " + e.getMessage(), e);
        }
    }

    // â”€â”€â”€ Response parser â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    private QueryInterpretation parseClaudeResponse(String jsonResponse) throws Exception {
        try {
            // Strip markdown code fences Claude sometimes adds
            String cleanJson = jsonResponse
                    .replaceAll("(?s)```json\\s*", "")
                    .replaceAll("(?s)```\\s*",      "")
                    .trim();

            log.debug("Parsing Claude JSON: {}", cleanJson);

            QueryInterpretation interp = objectMapper.readValue(
                    cleanJson, QueryInterpretation.class);

            // Set safe defaults for nullable fields
            if (interp.getTargetColumns() == null)
                interp.setTargetColumns(new ArrayList<>());
            if (interp.getAlternativeInterpretations() == null)
                interp.setAlternativeInterpretations(new ArrayList<>());
            if (interp.getQueryType() == null)
                interp.setQueryType("aggregation");
            if (interp.getOperation() == null)
                interp.setOperation("count");
            if (interp.getConfidence() == 0.0)
                interp.setConfidence(0.85);

            return interp;

        } catch (Exception e) {
            // âœ… FIX 10: log the raw response so parse failures are debuggable
            log.error("Failed to parse Claude response. Raw: {}", jsonResponse, e);

            // Return a safe fallback rather than crashing the request
            QueryInterpretation fallback = new QueryInterpretation();
            fallback.setQueryType("aggregation");
            fallback.setOperation("count");
            fallback.setTargetColumns(new ArrayList<>());
            fallback.setAlternativeInterpretations(new ArrayList<>());
            fallback.setConfidence(0.5);
            log.warn("Using fallback interpretation due to parse failure");
            return fallback;
        }
    }
}