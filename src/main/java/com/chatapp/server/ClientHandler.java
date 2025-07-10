package com.chatapp.server;

import com.chatapp.common.*;
import com.chatapp.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Handles communication with a single client
 */
public class ClientHandler implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);
    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    
    private final Socket clientSocket;
    private final ChatServer server;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private final BlockingQueue<NetworkMessage> messageQueue;
    
    private User authenticatedUser;
    private boolean isConnected;
    private String currentRoomId;
    private String userId; // Add userId field
    
    public ClientHandler(Socket clientSocket, ChatServer server) throws IOException {
        this.clientSocket = clientSocket;
        this.server = server;
        this.reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        this.writer = new PrintWriter(clientSocket.getOutputStream(), true);
        this.messageQueue = new LinkedBlockingQueue<>();
        this.isConnected = true;
        
        // Start message sender thread
        Thread senderThread = new Thread(this::messageSender);
        senderThread.setDaemon(true);
        senderThread.start();
    }
    
    @Override
    public void run() {
        try {
            logger.info("Client connected from: {}", clientSocket.getRemoteSocketAddress());
            
            String inputLine;
            while (isConnected && (inputLine = reader.readLine()) != null) {
                try {
                    NetworkMessage message = objectMapper.readValue(inputLine, NetworkMessage.class);
                    server.handleMessage(this, message);
                } catch (Exception e) {
                    logger.error("Error processing message from client: {}", e.getMessage());
                    sendError("Invalid message format");
                }
            }
        } catch (IOException e) {
            logger.info("Client disconnected: {}", e.getMessage());
        } finally {
            disconnect();
        }
    }
    
    /**
     * Send a message to the client
     */
    public void sendMessage(NetworkMessage message) {
        if (isConnected) {
            messageQueue.offer(message);
        }
    }
    
    /**
     * Message sender thread to avoid blocking
     */
    private void messageSender() {
        while (isConnected) {
            try {
                NetworkMessage message = messageQueue.take();
                String json = objectMapper.writeValueAsString(message);
                writer.println(json);
                
                if (writer.checkError()) {
                    logger.warn("Error sending message to client");
                    disconnect();
                    break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error in message sender: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Send an error message to the client
     */
    public void sendError(String errorMessage) {
        // Create a simple error response - this would be implemented based on the specific error type
        logger.warn("Sending error to client: {}", errorMessage);
    }
    
    /**
     * Disconnect the client
     */
    public void disconnect() {
        if (isConnected) {
            isConnected = false;
            
            // Leave current room if in one
            if (currentRoomId != null && authenticatedUser != null) {
                // Room leave logic would be implemented here
                logger.info("User {} leaving room {}", authenticatedUser.getUsername(), currentRoomId);
            }
            
            // Remove from server's client list
            if (authenticatedUser != null) {
                server.removeClient(authenticatedUser.getId());
            }
            
            try {
                clientSocket.close();
            } catch (IOException e) {
                logger.error("Error closing client socket: {}", e.getMessage());
            }
            
            logger.info("Client disconnected: {}", 
                authenticatedUser != null ? authenticatedUser.getUsername() : "Unknown");
        }
    }
    
    /**
     * Send login response to client
     */
    public void sendLoginResponse(boolean success, String message, String userId, boolean requiresTwoFactor) {
        try {
            LoginResponse response = new LoginResponse(success, message, userId, requiresTwoFactor);
            sendMessage(response);
        } catch (Exception e) {
            logger.error("Error sending login response: {}", e.getMessage());
        }
    }
    
    /**
     * Send register response to client
     */
    public void sendRegisterResponse(boolean success, String message, String userId) {
        try {
            RegisterResponse response = new RegisterResponse(success, message, null); // QR code data can be null for now
            sendMessage(response);
        } catch (Exception e) {
            logger.error("Error sending register response: {}", e.getMessage());
        }
    }
    
    /**
     * Send two-factor authentication response to client
     */
    public void sendTwoFactorResponse(boolean success, String message) {
        try {
            TwoFactorResponse response = new TwoFactorResponse(success, message);
            sendMessage(response);
        } catch (Exception e) {
            logger.error("Error sending 2FA response: {}", e.getMessage());
        }
    }
    
    // Getters and setters
    public User getAuthenticatedUser() {
        return authenticatedUser;
    }
    
    public void setAuthenticatedUser(User user) {
        this.authenticatedUser = user;
    }
    
    public String getCurrentRoomId() {
        return currentRoomId;
    }
    
    public void setCurrentRoomId(String roomId) {
        this.currentRoomId = roomId;
    }
    
    public boolean isConnected() {
        return isConnected;
    }
    
    public Socket getClientSocket() {
        return clientSocket;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    @Override
    public String toString() {
        return String.format("ClientHandler{user=%s, room=%s, connected=%s}", 
            authenticatedUser != null ? authenticatedUser.getUsername() : "Unknown",
            currentRoomId != null ? currentRoomId : "None",
            isConnected);
    }
}
