package com.interview.showcase.controller;

import com.interview.showcase.agent.Agent;
import com.interview.showcase.agent.AgentResponse;
import com.interview.showcase.agent.registry.AgentRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API for interacting with agents
 * 
 * Interview talking points:
 * - REST API design
 * - Request/response mapping
 * - Error handling in REST
 */
@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {
    
    private final AgentRegistry agentRegistry;
    
    /**
     * List all registered agents
     */
    @GetMapping
    public List<Map<String, String>> listAgents() {
        return agentRegistry.getAll().stream()
            .map(agent -> Map.of(
                "name", agent.getName(),
                "description", agent.getDescription(),
                "healthy", String.valueOf(agent.isHealthy())
            ))
            .toList();
    }
    
    /**
     * Process a query with specific agent
     */
    @PostMapping("/{agentName}/process")
    public AgentResponse processQuery(
            @PathVariable String agentName,
            @RequestBody Map<String, Object> payload) {
        
        return agentRegistry.get(agentName)
            .map(agent -> {
                String query = (String) payload.getOrDefault("query", "");
                @SuppressWarnings("unchecked")
                Map<String, Object> context = (Map<String, Object>) payload.getOrDefault("context", Map.of());
                return agent.process(query, context);
            })
            .orElse(AgentResponse.failure(agentName, "NOT_FOUND", 
                "Agent not found: " + agentName).build());
    }
    
    /**
     * Check agent health status
     */
    @GetMapping("/{agentName}/health")
    public Map<String, Object> agentHealth(@PathVariable String agentName) {
        return agentRegistry.get(agentName)
            .map(agent -> {
                Map<String, Object> response = Map.of(
                    "agent", agent.getName(),
                    "healthy", agent.isHealthy(),
                    "description", agent.getDescription()
                );
                return response;
            })
            .orElse(Map.of("error", "Agent not found"));
    }
}

