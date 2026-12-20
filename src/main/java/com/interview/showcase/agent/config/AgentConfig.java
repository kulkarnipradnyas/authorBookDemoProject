package com.interview.showcase.agent.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents agent configuration from YAML file
 * Maps to .agent YAML structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentConfig {
    private AgentMetadata agent;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentMetadata {
        private String name;
        private String description;
        private String version;
        private List<String> capabilities;
        private ConfigSettings config;
        private List<ActionHandler> handlers;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConfigSettings {
        private String timeout;
        private int maxResults;
        private boolean cacheEnabled;
        private String cacheTtl;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActionHandler {
        private String action;
        private String service;
        private String method;
        private List<String> params;
        private String transform;
    }
}
