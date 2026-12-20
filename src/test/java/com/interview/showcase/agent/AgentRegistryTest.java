package com.interview.showcase.agent;

import com.interview.showcase.agent.registry.AgentRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Agent Registry and Agent Framework
 * 
 * Interview talking points:
 * - Spring Boot test context
 * - Integration testing with real Spring context
 * - Testing interface implementations
 */
@SpringBootTest
class AgentRegistryTest {
    
    @Autowired
    private AgentRegistry agentRegistry;
    
    @Test
    void testAgentRegistryInitialized() {
        assertNotNull(agentRegistry, "Agent registry should be initialized");
        assertTrue(agentRegistry.getCount() > 0, "Should have at least one registered agent");
    }
    
    @Test
    void testHealthyAgentsFilter() {
        var healthyAgents = agentRegistry.getHealthyAgents();
        assertTrue(healthyAgents.size() > 0, "Should have healthy agents");
        assertTrue(healthyAgents.stream().allMatch(Agent::isHealthy), 
            "All returned agents should be healthy");
    }
    
    @Test
    void testAgentProcessing() {
        var agents = agentRegistry.getAll();
        assertTrue(agents.size() > 0, "Should have agents to test");
        
        var agent = agents.iterator().next();
        AgentResponse response = agent.process("test query", Map.of());
        
        assertNotNull(response, "Agent response should not be null");
        assertNotNull(response.getAgentName(), "Response should have agent name");
        assertNotNull(response.getTimestamp(), "Response should have timestamp");
    }
    
    @Test
    void testAgentRegistryExists() {
        assertFalse(agentRegistry.getCount() == 0, "Registry should contain agents");
        
        var allAgents = agentRegistry.getAll();
        for (Agent agent : allAgents) {
            assertTrue(agentRegistry.exists(agent.getName()), 
                "Registry should contain registered agent: " + agent.getName());
            assertTrue(agentRegistry.get(agent.getName()).isPresent(), 
                "Should be able to retrieve registered agent: " + agent.getName());
        }
    }
    
    @Test
    void testAgentGetMethodReturnsCorrectAgent() {
        var agents = agentRegistry.getAll();
        assertTrue(agents.size() > 0, "Should have agents");
        
        var firstAgent = agents.iterator().next();
        var retrieved = agentRegistry.get(firstAgent.getName());
        
        assertTrue(retrieved.isPresent(), "Should retrieve agent by name");
        assertEquals(firstAgent.getName(), retrieved.get().getName(), 
            "Retrieved agent should have same name");
    }
    
    @Test
    void testAgentResponseMetadata() {
        var agents = agentRegistry.getAll();
        assertTrue(agents.size() > 0, "Should have agents");
        
        var agent = agents.iterator().next();
        var response = agent.process("test", Map.of());
        
        assertTrue(response.getExecutionTimeMs() >= 0, 
            "Execution time should be non-negative");
        assertNotNull(response.getAgentName(), "Agent name should be set in response");
    }
}
