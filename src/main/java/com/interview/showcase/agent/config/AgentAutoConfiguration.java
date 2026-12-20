package com.interview.showcase.agent.config;

import com.interview.showcase.agent.Agent;
import com.interview.showcase.agent.impl.ConfigurableAgent;
import com.interview.showcase.agent.registry.AgentRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Auto-configuration for agent framework
 * Discovers and registers all agents (Java + YAML-based)
 * 
 * Interview talking points:
 * - Spring @Configuration for bean management
 * - ApplicationContext for bean discovery
 * - Spring Bean lifecycle management
 */
@Slf4j
@Configuration
public class AgentAutoConfiguration {
    
    @Autowired private ApplicationContext applicationContext;
    @Autowired private AgentConfigLoader configLoader;
    
    @Bean
    public AgentRegistry agentRegistry() throws Exception {
        AgentRegistry registry = new AgentRegistry();
        
        // 1. Register all Java-based @Component agents
        applicationContext.getBeansOfType(Agent.class).forEach((name, agent) -> {
            registry.register(agent);
            log.info("Registered Java agent: {} ({})", agent.getName(), name);
        });
        
        // 2. Load and register YAML-based agents
        Path agentsDir = Paths.get("src/main/resources/agents");
        try {
            var configs = configLoader.loadDirectory(agentsDir);
            configs.forEach((name, config) -> {
                var configurableAgent = new ConfigurableAgent(config, 
                    applicationContext.getBeansOfType(Object.class));
                registry.register(configurableAgent);
                log.info("Registered YAML agent: {}", name);
            });
        } catch (Exception e) {
            log.warn("No YAML agents found or error loading: {}", e.getMessage());
        }
        
        log.info("Agent Registry initialized with {} agents", registry.getCount());
        return registry;
    }
}
