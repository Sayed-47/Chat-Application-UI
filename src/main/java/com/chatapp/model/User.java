package com.chatapp.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a user in the chat application
 */
public class User {
    private final String id;
    private final String username;
    private final String fullName;
    private final String email;
    private final boolean twoFactorEnabled;
    private final String secretKey; // For TOTP 2FA
    private final LocalDateTime lastLogin;
    private final UserStatus status;
    
    public enum UserStatus {
        ONLINE, OFFLINE, AWAY, BUSY
    }
    
    @JsonCreator
    public User(@JsonProperty("id") String id,
                @JsonProperty("username") String username,
                @JsonProperty("fullName") String fullName,
                @JsonProperty("email") String email,
                @JsonProperty("twoFactorEnabled") boolean twoFactorEnabled,
                @JsonProperty("secretKey") String secretKey,
                @JsonProperty("lastLogin") LocalDateTime lastLogin,
                @JsonProperty("status") UserStatus status) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.twoFactorEnabled = twoFactorEnabled;
        this.secretKey = secretKey;
        this.lastLogin = lastLogin;
        this.status = status;
    }
    
    // Builder pattern for easier object creation
    public static class Builder {
        private String id;
        private String username;
        private String fullName;
        private String email;
        private boolean twoFactorEnabled = false;
        private String secretKey;
        private LocalDateTime lastLogin;
        private UserStatus status = UserStatus.OFFLINE;
        
        public Builder setId(String id) {
            this.id = id;
            return this;
        }
        
        public Builder setUsername(String username) {
            this.username = username;
            return this;
        }
        
        public Builder setFullName(String fullName) {
            this.fullName = fullName;
            return this;
        }
        
        public Builder setEmail(String email) {
            this.email = email;
            return this;
        }
        
        public Builder setTwoFactorEnabled(boolean enabled) {
            this.twoFactorEnabled = enabled;
            return this;
        }
        
        public Builder setSecretKey(String secretKey) {
            this.secretKey = secretKey;
            return this;
        }
        
        public Builder setLastLogin(LocalDateTime lastLogin) {
            this.lastLogin = lastLogin;
            return this;
        }
        
        public Builder setStatus(UserStatus status) {
            this.status = status;
            return this;
        }
        
        public User build() {
            return new User(id, username, fullName, email, twoFactorEnabled, secretKey, lastLogin, status);
        }
    }
    
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
    public String getSecretKey() { return secretKey; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public UserStatus getStatus() { return status; }
    
    public User withStatus(UserStatus newStatus) {
        return new User(id, username, fullName, email, twoFactorEnabled, secretKey, lastLogin, newStatus);
    }
    
    public User withLastLogin(LocalDateTime newLastLogin) {
        return new User(id, username, fullName, email, twoFactorEnabled, secretKey, newLastLogin, status);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("User{username='%s', status=%s}", username, status);
    }
}
