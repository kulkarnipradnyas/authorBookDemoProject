package com.interview.showcase.agent.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads agent definitions from .agent YAML files
 * 
 * Interview talking points:
 * - Composition over inheritance (ObjectMapper)
 * - Exception handling (checked vs unchecked exceptions)
 * - Resource loading patterns
 */
@Slf4j
@Component
public class AgentConfigLoader {
    
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());
    
    /**
     * Load agent configuration from YAML file
     * @param filePath Path to .agent YAML file
     * @return Parsed AgentConfig
     */
    public AgentConfig load(Path filePath) throws IOException {
        log.info("Loading agent config from: {}", filePath);
        try {
            AgentConfig config = YAML_MAPPER.readValue(new File(filePath.toUri()), AgentConfig.class);
            log.info("Successfully loaded agent: {}", config.getAgent().getName());
            return config;
        } catch (IOException e) {
            log.error("Failed to load agent config from {}: {}", filePath, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Load all agents from directory
     * @param directory Directory containing .agent files
     * @return Map of agent name -> config
     */
    public Map<String, AgentConfig> loadDirectory(Path directory) throws IOException {
        Map<String, AgentConfig> configs = new HashMap<>();
        
        File dir = new File(directory.toUri());
        File[] files = dir.listFiles((d, name) -> name.endsWith(".agent"));
        
        if (files == null) {
            log.warn("No .agent files found in {}", directory);
            return configs;
        }
        
        for (File file : files) {
            try {
                AgentConfig config = load(file.toPath());
                configs.put(config.getAgent().getName(), config);
            } catch (IOException e) {
                log.error("Error loading {}: {}", file.getName(), e.getMessage());
            }
        }
        
        return configs;
    }
}
