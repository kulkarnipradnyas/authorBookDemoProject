package com.interview.showcase.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

/**
 * Standardized response format for all agents
 * Uses builder pattern for clean construction
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentResponse {
    private boolean success;
    private String agentName;
    private Map<String, Object> data;
    private String errorCode;
    private String errorMessage;
    private long executionTimeMs;
    private String timestamp;
    private Map<String, String> metadata;
    
    public static AgentResponseBuilder success(String agentName) {
        return builder()
            .success(true)
            .agentName(agentName)
            .timestamp(Instant.now().toString());
    }
    
    public static AgentResponseBuilder failure(String agentName, String errorCode, String errorMessage) {
        return builder()
            .success(false)
            .agentName(agentName)
            .errorCode(errorCode)
            .errorMessage(errorMessage)
            .timestamp(Instant.now().toString());
    }
}
