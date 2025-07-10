package com.chatapp.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a chat message in the application
 */
public class Message {
    private final String id;
    private final String senderId;
    private final String senderUsername;
    private final String content;
    private final LocalDateTime timestamp;
    private final MessageType type;
    
    public enum MessageType {
        TEXT, SYSTEM, JOIN, LEAVE, PRIVATE
    }
    
    @JsonCreator
    public Message(@JsonProperty("id") String id,
                   @JsonProperty("senderId") String senderId,
                   @JsonProperty("senderUsername") String senderUsername,
                   @JsonProperty("content") String content,
                   @JsonProperty("timestamp") LocalDateTime timestamp,
                   @JsonProperty("type") MessageType type) {
        this.id = id;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.content = content;
        this.timestamp = timestamp;
        this.type = type;
    }
    
    public String getId() { return id; }
    public String getSenderId() { return senderId; }
    public String getSenderUsername() { return senderUsername; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public MessageType getType() { return type; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Message message = (Message) o;
        return Objects.equals(id, message.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %s", timestamp, senderUsername, content);
    }
}
