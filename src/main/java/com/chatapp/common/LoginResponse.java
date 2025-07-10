package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Login response message
 */
public class LoginResponse extends NetworkMessage {
    private final boolean success;
    private final String message;
    private final String userId;
    private final boolean requiresTwoFactor;
    
    @JsonCreator
    public LoginResponse(@JsonProperty("success") boolean success,
                        @JsonProperty("message") String message,
                        @JsonProperty("userId") String userId,
                        @JsonProperty("requiresTwoFactor") boolean requiresTwoFactor) {
        super(MessageType.LOGIN_RESPONSE);
        this.success = success;
        this.message = message;
        this.userId = userId;
        this.requiresTwoFactor = requiresTwoFactor;
    }
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getUserId() { return userId; }
    public boolean requiresTwoFactor() { return requiresTwoFactor; }
}
