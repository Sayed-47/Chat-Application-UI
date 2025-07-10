package com.chatapp.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Server configuration management for ChatApp
 * Handles environment-specific settings for development and production deployment
 * Implements Builder pattern for flexible configuration creation
 * 
 * @author ChatApp Team
 * @version 1.0.0
 * @since 2025-07-10
 */
public class ServerConfig {
    private static final String CONFIG_FILE = "server.properties";
    private static final String DEFAULT_HOST = "0.0.0.0";
    private static final int DEFAULT_PORT = 8080;
    private static final String DEFAULT_ENVIRONMENT = "development";
    
    private final String host;
    private final int port;
    private final String environment;
    private final boolean enableSSL;
    private final int maxConnections;
    private final long sessionTimeout;
    private final String logLevel;
    
    /**
     * Private constructor implementing Builder pattern for immutable configuration
     * 
     * @param builder Configuration builder instance
     */
    private ServerConfig(Builder builder) {
        this.host = builder.host;
        this.port = builder.port;
        this.environment = builder.environment;
        this.enableSSL = builder.enableSSL;
        this.maxConnections = builder.maxConnections;
        this.sessionTimeout = builder.sessionTimeout;
        this.logLevel = builder.logLevel;
    }
    
    /**
     * Factory method to load configuration from properties file or environment variables
     * Environment variables take precedence over properties file for security
     * 
     * @return ServerConfig instance with loaded settings
     */
    public static ServerConfig load() {
        Properties props = new Properties();
        
        // Load from properties file if exists
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            System.out.println("✅ Configuration loaded from " + CONFIG_FILE);
        } catch (IOException e) {
            System.out.println("⚠️  Configuration file not found, using defaults and environment variables");
        }
        
        return new Builder()
            .host(getConfigValue("SERVER_HOST", props.getProperty("server.host", DEFAULT_HOST)))
            .port(Integer.parseInt(getConfigValue("SERVER_PORT", props.getProperty("server.port", String.valueOf(DEFAULT_PORT)))))
            .environment(getConfigValue("ENVIRONMENT", props.getProperty("environment", DEFAULT_ENVIRONMENT)))
            .enableSSL(Boolean.parseBoolean(getConfigValue("ENABLE_SSL", props.getProperty("enable.ssl", "false"))))
            .maxConnections(Integer.parseInt(getConfigValue("MAX_CONNECTIONS", props.getProperty("max.connections", "100"))))
            .sessionTimeout(Long.parseLong(getConfigValue("SESSION_TIMEOUT", props.getProperty("session.timeout", "1800000"))))
            .logLevel(getConfigValue("LOG_LEVEL", props.getProperty("log.level", "INFO")))
            .build();
    }
    
    /**
     * Get configuration value with environment variable precedence
     * Implements security best practice of using environment variables for sensitive data
     * 
     * @param envVar Environment variable name
     * @param defaultValue Default value if not found
     * @return Configuration value
     */
    private static String getConfigValue(String envVar, String defaultValue) {
        String envValue = System.getenv(envVar);
        return envValue != null ? envValue : defaultValue;
    }
    
    // Getters following JavaBean conventions
    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getEnvironment() { return environment; }
    public boolean isEnableSSL() { return enableSSL; }
    public int getMaxConnections() { return maxConnections; }
    public long getSessionTimeout() { return sessionTimeout; }
    public String getLogLevel() { return logLevel; }
    
    /**
     * Check if running in production environment
     * 
     * @return true if production environment
     */
    public boolean isProduction() {
        return "production".equalsIgnoreCase(environment);
    }
    
    /**
     * Builder pattern implementation for ServerConfig
     * Provides fluent interface for configuration creation
     */
    public static class Builder {
        private String host = DEFAULT_HOST;
        private int port = DEFAULT_PORT;
        private String environment = DEFAULT_ENVIRONMENT;
        private boolean enableSSL = false;
        private int maxConnections = 100;
        private long sessionTimeout = 1800000; // 30 minutes
        private String logLevel = "INFO";
        
        public Builder host(String host) {
            this.host = host;
            return this;
        }
        
        public Builder port(int port) {
            this.port = port;
            return this;
        }
        
        public Builder environment(String environment) {
            this.environment = environment;
            return this;
        }
        
        public Builder enableSSL(boolean enableSSL) {
            this.enableSSL = enableSSL;
            return this;
        }
        
        public Builder maxConnections(int maxConnections) {
            this.maxConnections = maxConnections;
            return this;
        }
        
        public Builder sessionTimeout(long sessionTimeout) {
            this.sessionTimeout = sessionTimeout;
            return this;
        }
        
        public Builder logLevel(String logLevel) {
            this.logLevel = logLevel;
            return this;
        }
        
        public ServerConfig build() {
            return new ServerConfig(this);
        }
    }
    
    @Override
    public String toString() {
        return String.format("ServerConfig{host='%s', port=%d, environment='%s', ssl=%b, maxConnections=%d, logLevel='%s'}",
                host, port, environment, enableSSL, maxConnections, logLevel);
    }
}
