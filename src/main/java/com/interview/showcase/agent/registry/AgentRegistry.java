package com.interview.showcase.agent.registry;

import com.interview.showcase.agent.Agent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Central registry for all agents (Java-based and config-driven)
 * 
 * Interview talking points:
 * - Registry pattern (centralized management)
 * - Singleton pattern (one registry per app)
 * - Collection management (Map<String, Agent>)
 */
@Slf4j
@Component
public class AgentRegistry {
    
    private final Map<String, Agent> agents = new HashMap<>();
    
    /**
     * Register an agent in the registry
     */
    public void register(Agent agent) {
        log.info("Registering agent: {} - {}", agent.getName(), agent.getDescription());
        agents.put(agent.getName(), agent);
    }
    
    /**
     * Unregister an agent
     */
    public void unregister(String agentName) {
        log.info("Unregistering agent: {}", agentName);
        agents.remove(agentName);
    }
    
    /**
     * Get agent by name
     */
    public Optional<Agent> get(String agentName) {
        return Optional.ofNullable(agents.get(agentName));
    }
    
    /**
     * Get all agents
     */
    public Collection<Agent> getAll() {
        return new ArrayList<>(agents.values());
    }
    
    /**
     * Get all healthy agents
     */
    public List<Agent> getHealthyAgents() {
        return agents.values().stream()
            .filter(Agent::isHealthy)
            .toList();
    }
    
    /**
     * Get agent count
     */
    public int getCount() {
        return agents.size();
    }
    
    /**
     * Check if agent exists
     */
    public boolean exists(String agentName) {
        return agents.containsKey(agentName);
    }
}
