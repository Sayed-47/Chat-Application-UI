package com.chatapp.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

/**
 * Unit tests for the User model class
 */
class UserTest {
    
    private User.Builder userBuilder;
    
    @BeforeEach
    void setUp() {
        userBuilder = new User.Builder()
            .setId("user123")
            .setUsername("testuser")
            .setEmail("test@example.com");
    }
    
    @Test
    void testUserCreation() {
        User user = userBuilder.build();
        
        assertEquals("user123", user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals(User.UserStatus.OFFLINE, user.getStatus());
        assertFalse(user.isTwoFactorEnabled());
    }
    
    @Test
    void testUserWithTwoFactor() {
        User user = userBuilder
            .setTwoFactorEnabled(true)
            .setSecretKey("ABCDEFGH12345678")
            .build();
        
        assertTrue(user.isTwoFactorEnabled());
        assertEquals("ABCDEFGH12345678", user.getSecretKey());
    }
    
    @Test
    void testUserStatusUpdate() {
        User user = userBuilder.setStatus(User.UserStatus.ONLINE).build();
        assertEquals(User.UserStatus.ONLINE, user.getStatus());
        
        User updatedUser = user.withStatus(User.UserStatus.AWAY);
        assertEquals(User.UserStatus.AWAY, updatedUser.getStatus());
        assertEquals(User.UserStatus.ONLINE, user.getStatus()); // Original unchanged
    }
    
    @Test
    void testUserLastLoginUpdate() {
        LocalDateTime loginTime = LocalDateTime.now();
        User user = userBuilder.setLastLogin(loginTime).build();
        
        assertEquals(loginTime, user.getLastLogin());
        
        LocalDateTime newLoginTime = LocalDateTime.now().plusHours(1);
        User updatedUser = user.withLastLogin(newLoginTime);
        
        assertEquals(newLoginTime, updatedUser.getLastLogin());
        assertEquals(loginTime, user.getLastLogin()); // Original unchanged
    }
    
    @Test
    void testUserEquality() {
        User user1 = userBuilder.build();
        User user2 = new User.Builder()
            .setId("user123")
            .setUsername("differentname")
            .setEmail("different@example.com")
            .build();
        
        assertEquals(user1, user2); // Should be equal based on ID
        assertEquals(user1.hashCode(), user2.hashCode());
    }
    
    @Test
    void testUserInequality() {
        User user1 = userBuilder.build();
        User user2 = new User.Builder()
            .setId("user456")
            .setUsername("testuser")
            .setEmail("test@example.com")
            .build();
        
        assertNotEquals(user1, user2); // Should not be equal due to different IDs
    }
}
