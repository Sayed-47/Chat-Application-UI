package com.chatapp.utils;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.List;

/**
 * Network utilities for ChatApp
 * Provides network information and connectivity testing
 * Implements proper error handling and cross-platform compatibility
 * 
 * @author ChatApp Team
 * @version 1.0.0
 * @since 2025-07-10
 */
public class NetworkUtils {
    
    /**
     * Get local IP address for server binding
     * Returns the first non-loopback IPv4 address found
     * 
     * @return Local IP address or localhost if not found
     */
    public static String getLocalIPAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                
                // Skip loopback and inactive interfaces
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }
                
                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    
                    // Return first IPv4 address that's not loopback
                    if (!address.isLoopbackAddress() && address.getHostAddress().indexOf(':') == -1) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            System.err.println("⚠️  Failed to get network interfaces: " + e.getMessage());
        }
        
        return "localhost";
    }
    
    /**
     * Get all available IP addresses
     * Useful for displaying connection options
     * 
     * @return List of available IP addresses
     */
    public static List<String> getAllIPAddresses() {
        List<String> addresses = new ArrayList<>();
        
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                
                if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                    continue;
                }
                
                Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress address = inetAddresses.nextElement();
                    
                    // Add IPv4 addresses only
                    if (!address.isLoopbackAddress() && address.getHostAddress().indexOf(':') == -1) {
                        addresses.add(address.getHostAddress());
                    }
                }
            }
        } catch (SocketException e) {
            System.err.println("⚠️  Failed to enumerate network interfaces: " + e.getMessage());
        }
        
        return addresses;
    }
    
    /**
     * Display network information for server setup
     * Helps users understand how to connect to the server
     * 
     * @param port Server port number
     */
    public static void displayNetworkInfo(int port) {
        System.out.println("\n🌐 Network Information:");
        System.out.println("======================");
        
        // Local connections
        System.out.println("📍 Local connections:");
        System.out.println("   localhost:" + port);
        System.out.println("   127.0.0.1:" + port);
        
        // Network connections
        List<String> addresses = getAllIPAddresses();
        if (!addresses.isEmpty()) {
            System.out.println("\n🔗 Network connections:");
            for (String address : addresses) {
                System.out.println("   " + address + ":" + port);
            }
        }
        
        // Production server
        System.out.println("\n🌍 Production server:");
        System.out.println("   165.232.178.17:" + port);
        
        System.out.println("\n💡 Tips:");
        System.out.println("   • Use localhost for local testing");
        System.out.println("   • Use network IP for LAN connections");
        System.out.println("   • Use production IP for global access");
    }
    
    /**
     * Test connectivity to a specific host and port
     * 
     * @param host Target host
     * @param port Target port
     * @return true if connection successful
     */
    public static boolean testConnection(String host, int port) {
        return HealthCheck.checkHealthWithTimeout(host, port, 5000);
    }
    
    /**
     * Get hostname for the current machine
     * 
     * @return Hostname or "unknown" if not available
     */
    public static String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (IOException e) {
            return "unknown";
        }
    }
}
