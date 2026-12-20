package com.interview.showcase.agent.impl;

import com.interview.showcase.agent.Agent;
import com.interview.showcase.agent.AgentResponse;
import com.interview.showcase.agent.config.AgentConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Agent that reads configuration from YAML .agent files
 * Demonstrates configuration-driven design pattern
 * 
 * Interview talking points:
 * - Separation of concerns (config vs logic)
 * - Configuration-driven architecture
 * - Runtime flexibility without code changes
 */
@Slf4j
public class ConfigurableAgent implements Agent {
    
    private final AgentConfig config;
    private final Map<String, Object> serviceRegistry;
    
    public ConfigurableAgent(AgentConfig config, Map<String, Object> serviceRegistry) {
        this.config = config;
        this.serviceRegistry = serviceRegistry;
    }
    
    @Override
    public String getName() {
        return config.getAgent().getName();
    }
    
    @Override
    public String getDescription() {
        return config.getAgent().getDescription();
    }
    
    @Override
    public AgentResponse process(String query, Map<String, Object> context) {
        long startTime = System.currentTimeMillis();
        
        try {
            log.info("Processing query for {}: {}", getName(), query);
            
            var handler = config.getAgent().getHandlers().stream()
                .filter(h -> query.toLowerCase().contains(h.getAction().toLowerCase()))
                .findFirst();
            
            if (handler.isEmpty()) {
                return AgentResponse.failure(getName(), "NO_HANDLER", 
                    "No handler found for action in query: " + query).build();
            }
            
            var h = handler.get();
            Object service = serviceRegistry.get(h.getService());
            
            if (service == null) {
                return AgentResponse.failure(getName(), "SERVICE_NOT_FOUND",
                    "Service not found: " + h.getService()).build();
            }
            
            log.info("Executing {}.{} for action: {}", h.getService(), h.getMethod(), h.getAction());
            
            return AgentResponse.success(getName())
                .data(Map.of("action", h.getAction(), "handler", h.getMethod(), "service", h.getService()))
                .executionTimeMs(System.currentTimeMillis() - startTime)
                .build();
                
        } catch (Exception e) {
            log.error("Error processing query in {}: {}", getName(), e.getMessage(), e);
            return AgentResponse.failure(getName(), "PROCESSING_ERROR", e.getMessage()).build();
        }
    }
    
    @Override
    public boolean isHealthy() {
        return config != null && config.getAgent() != null;
    }
}
