package com.interview.showcase.agent;

import java.util.Map;

/**
 * Core Agent interface - all agents (Java-based or config-driven) implement this
 * 
 * Interview talking points:
 * - Strategy Pattern (different implementations, same interface)
 * - Dependency inversion (depend on interface, not concrete classes)
 * - Loose coupling (agents are independent, interchangeable)
 */
public interface Agent {
    
    String getName();
    
    String getDescription();
    
    AgentResponse process(String query, Map<String, Object> context);
    
    boolean isHealthy();
}
