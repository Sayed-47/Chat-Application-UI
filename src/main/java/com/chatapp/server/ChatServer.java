package com.chatapp.server;

import com.chatapp.common.*;
import com.chatapp.config.ServerConfig;
import com.chatapp.model.ChatRoom;
import com.chatapp.model.Message;
import com.chatapp.model.User;
import com.chatapp.security.PasswordManager;
import com.chatapp.security.TwoFactorAuthManager;
import com.chatapp.utils.NetworkUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main chat server that handles client connections and message routing
 * Configured for local network testing with multiple devices
 */
public class ChatServer {
    private static final Logger logger = LoggerFactory.getLogger(ChatServer.class);
    private static final int DEFAULT_PORT = 8080;
    
    private final ServerConfig config;
    private final ExecutorService clientExecutor;
    private final Map<String, ClientHandler> connectedClients;
    private final Map<String, ChatRoom> chatRooms;
    private final Map<String, User> registeredUsers;
    private final Map<String, String> userPasswords; // userId -> hashedPassword
    private final Map<String, String> userSalts; // userId -> salt
    private final Map<String, String> pendingTwoFactorUsers; // userId -> temp session
    private final AtomicInteger userIdCounter;
    private final AtomicInteger roomIdCounter;
    
    private ServerSocket serverSocket;
    private boolean isRunning;
    
    /**
     * Constructor with configuration dependency injection
     */
    public ChatServer(ServerConfig config) {
        this.config = config;
        this.clientExecutor = Executors.newCachedThreadPool();
        this.connectedClients = new ConcurrentHashMap<>();
        this.chatRooms = new ConcurrentHashMap<>();
        this.registeredUsers = new ConcurrentHashMap<>();
        this.userPasswords = new ConcurrentHashMap<>();
        this.userSalts = new ConcurrentHashMap<>();
        this.pendingTwoFactorUsers = new ConcurrentHashMap<>();
        this.userIdCounter = new AtomicInteger(1);
        this.roomIdCounter = new AtomicInteger(1);
        
        initializeDefaultRooms();
    }
    
    /**
     * Default constructor for backward compatibility
     */
    public ChatServer() {
        this(ServerConfig.load());
    }
    
    public ChatServer(int port) {
        this(new ServerConfig.Builder().port(port).build());
    }
    
    /**
     * Initialize default chat rooms
     */
    private void initializeDefaultRooms() {
        ChatRoom generalRoom = new ChatRoom("1", "General", "General discussion room", 50, false, "system");
        ChatRoom techRoom = new ChatRoom("2", "Technology", "Technology discussion room", 30, false, "system");
        ChatRoom randomRoom = new ChatRoom("3", "Random", "Random chat room", 20, false, "system");
        
        chatRooms.put(generalRoom.getId(), generalRoom);
        chatRooms.put(techRoom.getId(), techRoom);
        chatRooms.put(randomRoom.getId(), randomRoom);
        
        roomIdCounter.set(4); // Next room will have ID 4
        
        logger.info("Initialized {} default rooms", chatRooms.size());
    }
    
    /**
     * Main entry point for ChatServer - configured for local network testing
     */
    public static void main(String[] args) {
        System.out.println("🚀 ChatApp Server Starting...");
        System.out.println("🏠 Local Network Mode - Perfect for WiFi testing!");
        System.out.println("================================");
        
        // Load configuration for local network
        ServerConfig config = new ServerConfig.Builder()
            .host("0.0.0.0")  // Bind to all interfaces for network access
            .port(8080)
            .environment("development")
            .maxConnections(10)  // Good for testing
            .build();
            
        System.out.println("📊 Configuration: " + config);
        
        // Display network information for local testing
        NetworkUtils.displayNetworkInfo(config.getPort());
        
        // Create and start server
        ChatServer server = new ChatServer(config);
        
        // Setup graceful shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n🛑 Shutting down server gracefully...");
            server.stop();
        }));
        
        try {
            server.start();
        } catch (Exception e) {
            System.err.println("❌ Failed to start server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Start the server
     */
    public void start() {
        if (isRunning) {
            throw new IllegalStateException("Server is already running");
        }
        
        try {
            InetAddress bindAddress = InetAddress.getByName(config.getHost());
            serverSocket = new ServerSocket(config.getPort(), 50, bindAddress);
            isRunning = true;
            
            String localIP = NetworkUtils.getLocalIPAddress();
            
            System.out.println("\n✅ Server started successfully");
            System.out.println("🌐 Host: " + config.getHost());
            System.out.println("🔌 Port: " + config.getPort());
            System.out.println("🏗️  Environment: " + config.getEnvironment());
            System.out.println("👥 Max Connections: " + config.getMaxConnections());
            
            System.out.println("\n📱 For local network testing:");
            System.out.println("   • This PC: localhost:" + config.getPort());
            System.out.println("   • Other devices on WiFi: " + localIP + ":" + config.getPort());
            System.out.println("\n💡 Share the IP " + localIP + ":" + config.getPort() + " with other devices!");
            
            logger.info("Chat server started on port {}", config.getPort());
            
            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                    String clientIP = clientSocket.getInetAddress().getHostAddress();
                    connectedClients.put(clientIP, clientHandler);
                    clientExecutor.submit(clientHandler);
                    
                    System.out.println("👤 New device connected: " + clientIP);
                    System.out.println("📈 Connected devices: " + connectedClients.size());
                    
                } catch (IOException e) {
                    if (isRunning) {
                        logger.error("Error accepting client connection: {}", e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            isRunning = false;
            logger.error("Failed to start server on {}:{}", config.getHost(), config.getPort(), e);
            throw new RuntimeException("Failed to start server", e);
        }
    }
    
    /**
     * Stop the server
     */
    public void stop() {
        if (!isRunning) {
            return;
        }
        
        System.out.println("🛑 Stopping server...");
        isRunning = false;
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            
            // Disconnect all clients
            System.out.println("👥 Disconnecting clients...");
            for (ClientHandler client : connectedClients.values()) {
                try {
                    client.disconnect();
                } catch (Exception e) {
                    logger.warn("Error disconnecting client", e);
                }
            }
            connectedClients.clear();
            
            // Shutdown thread pool
            clientExecutor.shutdown();
            if (!clientExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                clientExecutor.shutdownNow();
            }
            
            System.out.println("✅ Server stopped successfully");
            logger.info("ChatServer stopped");
            
        } catch (IOException | InterruptedException e) {
            System.err.println("⚠️  Error during server shutdown: " + e.getMessage());
            logger.error("Error during server shutdown", e);
        }
    }
    
    /**
     * Handle message from client
     */
    public void handleMessage(ClientHandler client, NetworkMessage message) {
        try {
            switch (message.getType()) {
                case LOGIN_REQUEST:
                    handleLoginRequest(client, message);
                    break;
                case REGISTER_REQUEST:
                    handleRegisterRequest(client, message);
                    break;
                case TWO_FACTOR_REQUEST:
                    handleTwoFactorRequest(client, message);
                    break;
                case CHAT_MESSAGE:
                    handleChatMessage(client, message);
                    break;
                case JOIN_ROOM_REQUEST:
                    handleRoomJoin(client, message);
                    break;
                case LEAVE_ROOM_REQUEST:
                    handleRoomLeave(client, message);
                    break;
                case USER_LIST_UPDATE:
                    handleUserListRequest(client, message);
                    break;
                case ROOM_LIST_REQUEST:
                    handleRoomListRequest(client, message);
                    break;
                default:
                    logger.warn("Unknown message type: {}", message.getType());
            }
        } catch (Exception e) {
            logger.error("Error handling message: {}", e.getMessage());
        }
    }
    
    /**
     * Handle login request
     */
    private void handleLoginRequest(ClientHandler client, NetworkMessage message) {
        try {
            LoginRequest loginRequest = (LoginRequest) message;
            String username = loginRequest.getUsername();
            String password = loginRequest.getPassword();
            
            logger.info("Login attempt for user: {}", username);
            
            // Find user by username
            User user = registeredUsers.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElse(null);
                
            if (user == null) {
                client.sendLoginResponse(false, "User not found", null, false);
                return;
            }
            
            // Verify password
            String userId = user.getId();
            String storedHash = userPasswords.get(userId);
            String salt = userSalts.get(userId);
            
            if (!PasswordManager.verifyPassword(password, storedHash, salt)) {
                client.sendLoginResponse(false, "Invalid password", null, false);
                return;
            }
            
            // Check if 2FA is required
            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                // For demo purposes, we'll skip 2FA if email is example.com
                if (user.getEmail().endsWith("@example.com")) {
                    // Skip 2FA for demo accounts
                    client.setUserId(userId);
                    client.sendLoginResponse(true, "Login successful", userId, false);
                } else {
                    // Real 2FA would be implemented here
                    client.sendLoginResponse(false, "2FA required", userId, true);
                }
                return;
            }
            
            // Login successful
            client.setUserId(userId);
            client.sendLoginResponse(true, "Login successful", userId, false);
            
        } catch (Exception e) {
            logger.error("Error handling login request: {}", e.getMessage());
            client.sendLoginResponse(false, "Server error", null, false);
        }
    }
    
    /**
     * Handle register request
     */
    private void handleRegisterRequest(ClientHandler client, NetworkMessage message) {
        try {
            RegisterRequest registerRequest = (RegisterRequest) message;
            String username = registerRequest.getUsername();
            String fullName = registerRequest.getFullName();
            String email = registerRequest.getEmail();
            String password = registerRequest.getPassword();
            
            logger.info("Registration attempt for user: {}", username);
            
            // Check if username already exists
            boolean usernameExists = registeredUsers.values().stream()
                .anyMatch(u -> u.getUsername().equals(username));
                
            if (usernameExists) {
                client.sendRegisterResponse(false, "Username already exists", null);
                return;
            }
            
            // Check if email already exists
            boolean emailExists = registeredUsers.values().stream()
                .anyMatch(u -> u.getEmail().equals(email));
                
            if (emailExists) {
                client.sendRegisterResponse(false, "Email already registered", null);
                return;
            }
            
            // Create new user
            String userId = "user" + userIdCounter.getAndIncrement();
            
            // Generate salt and hash password
            String salt = PasswordManager.generateSalt();
            String hashedPassword = PasswordManager.hashPassword(password, salt);
            
            // Create user
            User newUser = new User.Builder()
                .setId(userId)
                .setUsername(username)
                .setFullName(fullName)
                .setEmail(email)
                .setStatus(User.UserStatus.OFFLINE)
                .build();
            
            // Store user data
            registeredUsers.put(userId, newUser);
            userPasswords.put(userId, hashedPassword);
            userSalts.put(userId, salt);
            
            logger.info("User registered successfully: {}", username);
            client.sendRegisterResponse(true, "Registration successful", userId);
            
        } catch (Exception e) {
            logger.error("Error handling registration request: {}", e.getMessage());
            client.sendRegisterResponse(false, "Server error", null);
        }
    }
    
    /**
     * Handle 2FA verification request
     */
    private void handleTwoFactorRequest(ClientHandler client, NetworkMessage message) {
        try {
            TwoFactorRequest twoFactorRequest = (TwoFactorRequest) message;
            String userId = twoFactorRequest.getUserId();
            String code = twoFactorRequest.getCode();
            
            // For demo purposes, accept any 6-digit code
            if (code.length() == 6 && code.matches("\\d+")) {
                User user = registeredUsers.get(userId);
                if (user != null) {
                    client.setUserId(userId);
                    client.sendTwoFactorResponse(true, "2FA verification successful");
                } else {
                    client.sendTwoFactorResponse(false, "User not found");
                }
            } else {
                client.sendTwoFactorResponse(false, "Invalid verification code");
            }
        } catch (Exception e) {
            logger.error("Error handling 2FA request: {}", e.getMessage());
            client.sendTwoFactorResponse(false, "Server error");
        }
    }
    
    /**
     * Handle chat message
     */
    private void handleChatMessage(ClientHandler client, NetworkMessage message) {
        // Implementation for chat message handling
        logger.info("Chat message received from client");
    }
    
    /**
     * Handle room join request
     */
    private void handleRoomJoin(ClientHandler client, NetworkMessage message) {
        // Implementation for room join handling
        logger.info("Room join request received from client");
    }
    
    /**
     * Handle room leave request
     */
    private void handleRoomLeave(ClientHandler client, NetworkMessage message) {
        // Implementation for room leave handling
        logger.info("Room leave request received from client");
    }
    
    /**
     * Handle user list request
     */
    private void handleUserListRequest(ClientHandler client, NetworkMessage message) {
        // Implementation for user list handling
        logger.info("User list request received from client");
    }
    
    /**
     * Handle room list request
     */
    private void handleRoomListRequest(ClientHandler client, NetworkMessage message) {
        // Implementation for room list handling
        logger.info("Room list request received from client");
    }
    
    /**
     * Remove client from server
     */
    public void removeClient(String clientId) {
        ClientHandler client = connectedClients.remove(clientId);
        if (client != null) {
            System.out.println("👤 Device disconnected");
            System.out.println("📉 Connected devices: " + connectedClients.size());
            logger.info("Client removed: {}", clientId);
        }
    }
    
    /**
     * Get registered users (for admin purposes)
     */
    public Map<String, User> getRegisteredUsers() {
        return Collections.unmodifiableMap(registeredUsers);
    }
    
    /**
     * Get chat rooms
     */
    public Map<String, ChatRoom> getChatRooms() {
        return Collections.unmodifiableMap(chatRooms);
    }
}
