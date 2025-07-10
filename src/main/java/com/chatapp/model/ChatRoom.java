package com.chatapp.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents a chat room that can contain multiple users
 */
public class ChatRoom {
    private final String id;
    private final String name;
    private final String description;
    private final Map<String, User> users;
    private final List<Message> messageHistory;
    private final int maxUsers;
    private final boolean isPrivate;
    private final String ownerId;
    
    @JsonCreator
    public ChatRoom(@JsonProperty("id") String id,
                    @JsonProperty("name") String name,
                    @JsonProperty("description") String description,
                    @JsonProperty("maxUsers") int maxUsers,
                    @JsonProperty("isPrivate") boolean isPrivate,
                    @JsonProperty("ownerId") String ownerId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.users = new ConcurrentHashMap<>();
        this.messageHistory = Collections.synchronizedList(new ArrayList<>());
        this.maxUsers = maxUsers;
        this.isPrivate = isPrivate;
        this.ownerId = ownerId;
    }
    
    public boolean addUser(User user) {
        if (users.size() >= maxUsers) {
            return false;
        }
        users.put(user.getId(), user);
        return true;
    }
    
    public boolean removeUser(String userId) {
        return users.remove(userId) != null;
    }
    
    public void addMessage(Message message) {
        messageHistory.add(message);
        // Keep only last 1000 messages to prevent memory issues
        if (messageHistory.size() > 1000) {
            messageHistory.remove(0);
        }
    }
    
    public boolean isFull() {
        return users.size() >= maxUsers;
    }
    
    public boolean containsUser(String userId) {
        return users.containsKey(userId);
    }
    
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Map<String, User> getUsers() { return new HashMap<>(users); }
    public List<Message> getMessageHistory() { return new ArrayList<>(messageHistory); }
    public int getMaxUsers() { return maxUsers; }
    public boolean isPrivate() { return isPrivate; }
    public String getOwnerId() { return ownerId; }
    public int getCurrentUserCount() { return users.size(); }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatRoom chatRoom = (ChatRoom) o;
        return Objects.equals(id, chatRoom.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("ChatRoom{name='%s', users=%d/%d}", name, users.size(), maxUsers);
    }
}
