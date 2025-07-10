package com.chatapp.demo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Simple console-based chat application demo
 * This demonstrates the core functionality without JavaFX or external dependencies
 */
public class SimpleChatDemo {
    
    public static void main(String[] args) {
        System.out.println("🎯 ChatApp - Java OOP Chat Application Demo");
        System.out.println("==========================================");
        System.out.println();
        
        // Demo the User model
        System.out.println("📋 1. User Management Demo:");
        demoUserManagement();
        
        // Demo the ChatRoom model
        System.out.println("\n🏠 2. Chat Room Demo:");
        demoChatRoom();
        
        // Demo the Message system
        System.out.println("\n💬 3. Messaging Demo:");
        demoMessaging();
        
        // Demo Security features
        System.out.println("\n🔒 4. Security Demo:");
        demoSecurity();
        
        System.out.println("\n✅ Demo completed successfully!");
        System.out.println("\n📝 Note: This is a simplified demo. The full application");
        System.out.println("   requires Maven to run with JavaFX UI and full features.");
    }
    
    private static void demoUserManagement() {
        // Create users using Builder pattern
        SimpleUser user1 = new SimpleUser.Builder()
            .setId("user001")
            .setUsername("Alice")
            .setEmail("alice@example.com")
            .setStatus(SimpleUser.UserStatus.ONLINE)
            .build();
            
        SimpleUser user2 = new SimpleUser.Builder()
            .setId("user002")
            .setUsername("Bob")
            .setEmail("bob@example.com")
            .setStatus(SimpleUser.UserStatus.ONLINE)
            .build();
        
        System.out.println("   ✓ Created users: " + user1.getUsername() + ", " + user2.getUsername());
        System.out.println("   ✓ User status: " + user1.getUsername() + " is " + user1.getStatus());
        
        // Demonstrate immutable updates
        SimpleUser updatedUser = user1.withStatus(SimpleUser.UserStatus.AWAY);
        System.out.println("   ✓ Status update: " + updatedUser.getUsername() + " is now " + updatedUser.getStatus());
    }
    
    private static void demoChatRoom() {
        SimpleChatRoom room = new SimpleChatRoom("room001", "General Chat", "Main discussion room", 10);
        
        SimpleUser alice = new SimpleUser.Builder()
            .setId("user001").setUsername("Alice").setEmail("alice@example.com").build();
        SimpleUser bob = new SimpleUser.Builder()
            .setId("user002").setUsername("Bob").setEmail("bob@example.com").build();
        
        room.addUser(alice);
        room.addUser(bob);
        
        System.out.println("   ✓ Created room: " + room.getName());
        System.out.println("   ✓ Users in room: " + room.getCurrentUserCount() + "/" + room.getMaxUsers());
        System.out.println("   ✓ Room description: " + room.getDescription());
    }
    
    private static void demoMessaging() {
        SimpleMessage msg1 = new SimpleMessage("msg001", "user001", "Alice", 
            "Hello everyone! 👋", LocalDateTime.now(), SimpleMessage.MessageType.TEXT);
        
        SimpleMessage msg2 = new SimpleMessage("msg002", "user002", "Bob", 
            "Hey Alice! How's it going?", LocalDateTime.now(), SimpleMessage.MessageType.TEXT);
        
        SimpleMessage systemMsg = new SimpleMessage("msg003", "system", "System", 
            "Charlie joined the room", LocalDateTime.now(), SimpleMessage.MessageType.SYSTEM);
        
        System.out.println("   ✓ " + formatMessage(msg1));
        System.out.println("   ✓ " + formatMessage(msg2));
        System.out.println("   ✓ " + formatMessage(systemMsg));
    }
    
    private static void demoSecurity() {
        // Demo password strength validation
        String[] passwords = {"weak", "StrongPass123!", "test123", "MySecurePassword2024#"};
        
        System.out.println("   Password Strength Validation:");
        for (String password : passwords) {
            boolean isStrong = isPasswordStrong(password);
            System.out.println("   ✓ '" + password + "' -> " + (isStrong ? "Strong ✅" : "Weak ❌"));
        }
        
        // Demo 2FA secret generation
        String secret = generateSecretKey();
        System.out.println("   ✓ Generated 2FA secret: " + secret);
    }
    
    private static String formatMessage(SimpleMessage message) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("[%s] %s: %s", 
            message.getTimestamp().format(formatter),
            message.getSenderUsername(), 
            message.getContent());
    }
    
    // Simple password validation without external dependencies
    private static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) return false;
        
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
    
    // Simple secret key generation
    private static String generateSecretKey() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        StringBuilder secret = new StringBuilder();
        Random random = new Random();
        
        for (int i = 0; i < 16; i++) {
            secret.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return secret.toString();
    }
}

// Simplified models without external dependencies
class SimpleUser {
    private final String id, username, email;
    private final UserStatus status;
    private final LocalDateTime lastLogin;
    
    public enum UserStatus { ONLINE, OFFLINE, AWAY, BUSY }
    
    public SimpleUser(String id, String username, String email, UserStatus status, LocalDateTime lastLogin) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.status = status;
        this.lastLogin = lastLogin;
    }
    
    public static class Builder {
        private String id, username, email;
        private UserStatus status = UserStatus.OFFLINE;
        private LocalDateTime lastLogin = LocalDateTime.now();
        
        public Builder setId(String id) { this.id = id; return this; }
        public Builder setUsername(String username) { this.username = username; return this; }
        public Builder setEmail(String email) { this.email = email; return this; }
        public Builder setStatus(UserStatus status) { this.status = status; return this; }
        public Builder setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; return this; }
        
        public SimpleUser build() {
            return new SimpleUser(id, username, email, status, lastLogin);
        }
    }
    
    public SimpleUser withStatus(UserStatus newStatus) {
        return new SimpleUser(id, username, email, newStatus, lastLogin);
    }
    
    // Getters
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public UserStatus getStatus() { return status; }
    public LocalDateTime getLastLogin() { return lastLogin; }
}

class SimpleMessage {
    private final String id, senderId, senderUsername, content;
    private final LocalDateTime timestamp;
    private final MessageType type;
    
    public enum MessageType { TEXT, SYSTEM, JOIN, LEAVE }
    
    public SimpleMessage(String id, String senderId, String senderUsername, String content, 
                        LocalDateTime timestamp, MessageType type) {
        this.id = id;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.timestamp = timestamp;
        this.type = type;
    }
    
    // Getters
    public String getId() { return id; }
    public String getSenderId() { return senderId; }
    public String getSenderUsername() { return senderUsername; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public MessageType getType() { return type; }
}

class SimpleChatRoom {
    private final String id, name, description;
    private final Map<String, SimpleUser> users;
    private final int maxUsers;
    
    public SimpleChatRoom(String id, String name, String description, int maxUsers) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.maxUsers = maxUsers;
        this.users = new HashMap<>();
    }
    
    public boolean addUser(SimpleUser user) {
        if (users.size() >= maxUsers) return false;
        users.put(user.getId(), user);
        return true;
    }
    
    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getMaxUsers() { return maxUsers; }
    public int getCurrentUserCount() { return users.size(); }
}
