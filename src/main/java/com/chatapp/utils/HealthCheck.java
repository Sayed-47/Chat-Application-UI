package com.chatapp.utils;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Health check utility for ChatApp server
 * Used by Docker and monitoring systems to verify server status
 * Implements proper error handling and timeout management
 * 
 * @author ChatApp Team
 * @version 1.0.0
 * @since 2025-07-10
 */
public class HealthCheck {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;
    private static final int TIMEOUT = 5000; // 5 seconds timeout
    
    /**
     * Main method for health check execution
     * Returns 0 for healthy, 1 for unhealthy
     * 
     * @param args Command line arguments: [host] [port]
     */
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : DEFAULT_HOST;
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;
        
        System.out.println("🏥 ChatApp Health Check");
        System.out.println("Target: " + host + ":" + port);
        System.out.println("Timeout: " + TIMEOUT + "ms");
        
        boolean healthy = checkHealth(host, port);
        
        if (healthy) {
            System.out.println("✅ Server is healthy");
            System.exit(0);
        } else {
            System.out.println("❌ Server is unhealthy");
            System.exit(1);
        }
    }
    
    /**
     * Check if the server is healthy by attempting a socket connection
     * Implements comprehensive connectivity testing
     * 
     * @param host Server host address
     * @param port Server port number
     * @return true if server is healthy, false otherwise
     */
    public static boolean checkHealth(String host, int port) {
        // Step 1: DNS Resolution Check
        try {
            InetAddress address = InetAddress.getByName(host);
            System.out.println("🔍 DNS Resolution: " + address.getHostAddress());
        } catch (UnknownHostException e) {
            System.err.println("❌ DNS Resolution failed: " + e.getMessage());
            return false;
        }
        
        // Step 2: Socket Connection Check
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress(host, port), TIMEOUT);
            System.out.println("🔌 Socket Connection: Successful");
            return true;
        } catch (SocketTimeoutException e) {
            System.err.println("⏰ Connection timeout: Server not responding within " + TIMEOUT + "ms");
            return false;
        } catch (IOException e) {
            System.err.println("🔌 Socket Connection failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check health with custom timeout
     * 
     * @param host Server host address
     * @param port Server port number
     * @param timeout Timeout in milliseconds
     * @return true if server is healthy, false otherwise
     */
    public static boolean checkHealthWithTimeout(String host, int port, int timeout) {
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress(host, port), timeout);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
