package com.chatapp.demo;

import com.chatapp.common.LoginRequest;
import com.chatapp.common.LoginResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.*;
import java.net.Socket;

/**
 * Simple console-based client to test server functionality
 */
public class TestClient {
    private static final String HOST = "localhost";
    private static final int PORT = 8080;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        objectMapper.registerModule(new JavaTimeModule());
    }
    
    public static void main(String[] args) {
        try {
            // Connect to server
            Socket socket = new Socket(HOST, PORT);
            System.out.println("Connected to server: " + socket.getRemoteSocketAddress());
            
            // Set up streams
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            // Test login
            LoginRequest loginRequest = new LoginRequest("testuser", "password123");
            
            out.println(objectMapper.writeValueAsString(loginRequest));
            
            // Read response
            String response = in.readLine();
            System.out.println("Server response: " + response);
            
            // Parse response
            LoginResponse loginResponse = objectMapper.readValue(response, LoginResponse.class);
            
            System.out.println("Login successful: " + loginResponse.isSuccess());
            if (loginResponse.isSuccess()) {
                System.out.println("User ID: " + loginResponse.getUserId());
            } else {
                System.out.println("Login failed: " + loginResponse.getMessage());
            }
            
            // Close connection
            socket.close();
            System.out.println("Connection closed.");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
