package com.chatapp.client;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;
import java.util.Arrays;

/**
 * Manages consistent color assignment for different users in the chat interface.
 * Each user gets a unique color that persists throughout the session.
 */
public class UserColorManager {
    
    private static final List<String> USER_COLORS = Arrays.asList(
        "#f38ba8", // Pink
        "#89b4fa", // Blue  
        "#a6e3a1", // Green
        "#f9e2af", // Yellow
        "#fab387", // Orange
        "#94e2d5", // Teal
        "#cba6f7", // Purple
        "#eba0ac"  // Light Pink
    );
    
    private final Map<String, String> userColorMap = new ConcurrentHashMap<>();
    private int colorIndex = 0;
    
    private static UserColorManager instance;
    
    private UserColorManager() {}
    
    /**
     * Gets the singleton instance of UserColorManager
     * @return UserColorManager instance
     */
    public static synchronized UserColorManager getInstance() {
        if (instance == null) {
            instance = new UserColorManager();
        }
        return instance;
    }
    
    /**
     * Gets the color for a specific user
     * @param username The username to get color for
     * @return Hex color code
     */
    public String getUserColor(String username) {
        return userColorMap.computeIfAbsent(username, k -> {
            String color = USER_COLORS.get(colorIndex % USER_COLORS.size());
            colorIndex++;
            return color;
        });
    }
    
    /**
     * Gets the CSS style for a user's message
     * @param username The username
     * @return CSS style string for the user's text color
     */
    public String getUserStyle(String username) {
        String color = getUserColor(username);
        return String.format("-fx-text-fill: %s; -fx-font-weight: bold;", color);
    }
    
    /**
     * Removes a user's color assignment when they leave
     * @param username The username to remove
     */
    public void removeUser(String username) {
        userColorMap.remove(username);
    }
    
    /**
     * Clears all color assignments
     */
    public void clearAll() {
        userColorMap.clear();
        colorIndex = 0;
    }
    
    /**
     * Gets all currently assigned user colors
     * @return Map of username to color
     */
    public Map<String, String> getAllUserColors() {
        return new ConcurrentHashMap<>(userColorMap);
    }
}
