package com.chatapp.client;

import com.chatapp.common.*;
import com.chatapp.config.ClientConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Network client for communicating with the chat server
 * Updated to use ClientConfig for flexible server configuration
 */
public class NetworkClient {
    private static final Logger logger = LoggerFactory.getLogger(NetworkClient.class);
    private static final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    
    private final ClientConfig config;
    private boolean connected;
    
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    
    private final ConcurrentHashMap<Long, CompletableFuture<NetworkMessage>> pendingResponses;
    private final AtomicLong requestIdCounter;
    
    public NetworkClient() {
        this.config = new ClientConfig();
        this.connected = false;
        this.pendingResponses = new ConcurrentHashMap<>();
        this.requestIdCounter = new AtomicLong(0);
    }
    
    public NetworkClient(String host, int port) {
        this.config = new ClientConfig();
        this.config.setServerHost(host);
        this.config.setServerPort(port);
        this.connected = false;
        this.pendingResponses = new ConcurrentHashMap<>();
        this.requestIdCounter = new AtomicLong(0);
    }
    
    /**
     * Connect to the chat server using configuration
     */
    public boolean connect() {
        try {
            socket = new Socket(config.getServerHost(), config.getServerPort());
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            writer = new PrintWriter(socket.getOutputStream(), true);
            connected = true;
            
            // Start listening for responses
            Thread listenerThread = new Thread(this::listenForMessages);
            listenerThread.setDaemon(true);
            listenerThread.start();
            
            logger.info("Connected to server at {}:{}", config.getServerHost(), config.getServerPort());
            return true;
        } catch (IOException e) {
            logger.error("Failed to connect to server at {}:{} - {}", config.getServerHost(), config.getServerPort(), e.getMessage());
            return false;
        }
    }
    
    /**
     * Disconnect from the chat server
     */
    public void disconnect() {
        connected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing socket: {}", e.getMessage());
        }
        logger.info("Disconnected from server");
    }
    
    /**
     * Send a message to the server
     */
    public void sendMessage(String message) {
        if (connected) {
            // TODO: Implement actual message sending
            logger.debug("Sending message: {}", message);
        } else {
            logger.warn("Cannot send message - not connected to server");
        }
    }
    
    /**
     * Send a message to the server and wait for response
     */
    private CompletableFuture<NetworkMessage> sendMessageAndWaitForResponse(NetworkMessage message) {
        if (!connected) {
            CompletableFuture<NetworkMessage> future = new CompletableFuture<>();
            future.completeExceptionally(new IllegalStateException("Not connected to server"));
            return future;
        }
        
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            writer.println(jsonMessage);
            logger.debug("Sent message: {}", jsonMessage);
            
            // For simple request-response, we'll just wait for the next message
            CompletableFuture<NetworkMessage> future = new CompletableFuture<>();
            long requestId = requestIdCounter.incrementAndGet();
            pendingResponses.put(requestId, future);
            
            return future;
        } catch (Exception e) {
            logger.error("Error sending message: {}", e.getMessage());
            CompletableFuture<NetworkMessage> future = new CompletableFuture<>();
            future.completeExceptionally(e);
            return future;
        }
    }
    
    /**
     * Listen for incoming messages from server
     */
    private void listenForMessages() {
        try {
            String line;
            while (connected && (line = reader.readLine()) != null) {
                try {
                    NetworkMessage message = objectMapper.readValue(line, NetworkMessage.class);
                    logger.debug("Received message: {}", line);
                    
                    // Complete the first pending response (simple approach)
                    if (!pendingResponses.isEmpty()) {
                        Long firstKey = pendingResponses.keys().nextElement();
                        CompletableFuture<NetworkMessage> future = pendingResponses.remove(firstKey);
                        if (future != null) {
                            future.complete(message);
                        }
                    }
                } catch (Exception e) {
                    logger.error("Error parsing received message: {}", e.getMessage());
                }
            }
        } catch (IOException e) {
            if (connected) {
                logger.error("Error reading from server: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Send login request
     */
    public CompletableFuture<LoginResponse> login(String username, String password) {
        LoginRequest request = new LoginRequest(username, password);
        return sendMessageAndWaitForResponse(request)
                .thenApply(response -> (LoginResponse) response);
    }
    
    /**
     * Send registration request
     */
    public CompletableFuture<RegisterResponse> register(String username, String fullName, String password, String email) {
        RegisterRequest request = new RegisterRequest(username, fullName, password, email);
        return sendMessageAndWaitForResponse(request)
                .thenApply(response -> (RegisterResponse) response);
    }
    
    /**
     * Send two-factor authentication request
     */
    public CompletableFuture<TwoFactorResponse> sendTwoFactorCode(String userId, String code) {
        TwoFactorRequest request = new TwoFactorRequest(userId, code);
        return sendMessageAndWaitForResponse(request)
                .thenApply(response -> (TwoFactorResponse) response);
    }
    
    // Getters
    public boolean isConnected() {
        return connected;
    }
    
    public String getServerHost() {
        return config.getServerHost();
    }
    
    public int getServerPort() {
        return config.getServerPort();
    }
    
    public ClientConfig getConfig() {
        return config;
    }
}
