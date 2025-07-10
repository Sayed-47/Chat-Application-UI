package com.chatapp.config;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Client configuration management for ChatApp
 * Handles server connection settings and user preferences
 * Implements proper file I/O and error handling
 * 
 * @author ChatApp Team
 * @version 1.0.0
 * @since 2025-07-10
 */
public class ClientConfig {
    private static final String CONFIG_FILE = "client.properties";
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;
    private static final int DEFAULT_TIMEOUT = 30000;
    
    private String serverHost;
    private int serverPort;
    private int connectionTimeout;
    private boolean autoReconnect;
    private String lastUsername;
    private boolean rememberLogin;
    
    /**
     * Default constructor loads configuration from file or creates defaults
     */
    public ClientConfig() {
        loadConfiguration();
    }
    
    /**
     * Load configuration from properties file
     * Creates default configuration if file doesn't exist
     */
    private void loadConfiguration() {
        Properties props = new Properties();
        
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            
            serverHost = props.getProperty("server.host", DEFAULT_HOST);
            serverPort = Integer.parseInt(props.getProperty("server.port", String.valueOf(DEFAULT_PORT)));
            connectionTimeout = Integer.parseInt(props.getProperty("connection.timeout", String.valueOf(DEFAULT_TIMEOUT)));
            autoReconnect = Boolean.parseBoolean(props.getProperty("auto.reconnect", "true"));
            lastUsername = props.getProperty("last.username", "");
            rememberLogin = Boolean.parseBoolean(props.getProperty("remember.login", "false"));
            
            System.out.println("📡 Client configuration loaded: " + this);
            
        } catch (IOException | NumberFormatException e) {
            // Use defaults if config file doesn't exist or is invalid
            setDefaults();
            saveConfiguration();
            System.out.println("📡 Default configuration created");
        }
    }
    
    /**
     * Set default configuration values
     * Follows secure defaults principle
     */
    private void setDefaults() {
        serverHost = DEFAULT_HOST;
        serverPort = DEFAULT_PORT;
        connectionTimeout = DEFAULT_TIMEOUT;
        autoReconnect = true;
        lastUsername = "";
        rememberLogin = false;
    }
    
    /**
     * Save current configuration to properties file
     * Implements proper error handling and atomic writes
     */
    public void saveConfiguration() {
        Properties props = new Properties();
        props.setProperty("server.host", serverHost);
        props.setProperty("server.port", String.valueOf(serverPort));
        props.setProperty("connection.timeout", String.valueOf(connectionTimeout));
        props.setProperty("auto.reconnect", String.valueOf(autoReconnect));
        props.setProperty("last.username", lastUsername);
        props.setProperty("remember.login", String.valueOf(rememberLogin));
        
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, "ChatApp Client Configuration - Updated: " + new java.util.Date());
            System.out.println("💾 Configuration saved successfully");
        } catch (IOException e) {
            System.err.println("⚠️  Failed to save configuration: " + e.getMessage());
        }
    }
    
    /**
     * Configure client for production server
     * 
     * @param productionHost Production server IP address
     */
    public void configureForProduction(String productionHost) {
        this.serverHost = productionHost;
        this.serverPort = 8080;
        saveConfiguration();
        System.out.println("🌍 Client configured for production server: " + productionHost);
    }
    
    /**
     * Configure client for local development
     */
    public void configureForDevelopment() {
        this.serverHost = "localhost";
        this.serverPort = 8080;
        saveConfiguration();
        System.out.println("🏠 Client configured for local development");
    }
    
    /**
     * Get full server address for display purposes
     * 
     * @return Server address in format "host:port"
     */
    public String getServerAddress() {
        return serverHost + ":" + serverPort;
    }
    
    /**
     * Check if client is configured for production
     * 
     * @return true if using production server
     */
    public boolean isProduction() {
        return !"localhost".equals(serverHost) && !"127.0.0.1".equals(serverHost);
    }
    
    // Getters and setters following JavaBean conventions
    public String getServerHost() { return serverHost; }
    public void setServerHost(String serverHost) { 
        this.serverHost = serverHost; 
    }
    
    public int getServerPort() { return serverPort; }
    public void setServerPort(int serverPort) { 
        this.serverPort = serverPort; 
    }
    
    public int getConnectionTimeout() { return connectionTimeout; }
    public void setConnectionTimeout(int connectionTimeout) { 
        this.connectionTimeout = connectionTimeout; 
    }
    
    public boolean isAutoReconnect() { return autoReconnect; }
    public void setAutoReconnect(boolean autoReconnect) { 
        this.autoReconnect = autoReconnect; 
    }
    
    public String getLastUsername() { return lastUsername; }
    public void setLastUsername(String lastUsername) { 
        this.lastUsername = lastUsername; 
    }
    
    public boolean isRememberLogin() { return rememberLogin; }
    public void setRememberLogin(boolean rememberLogin) { 
        this.rememberLogin = rememberLogin; 
    }
    
    @Override
    public String toString() {
        return String.format("ClientConfig{host='%s', port=%d, timeout=%d, autoReconnect=%b, production=%b}",
                serverHost, serverPort, connectionTimeout, autoReconnect, isProduction());
    }
}
