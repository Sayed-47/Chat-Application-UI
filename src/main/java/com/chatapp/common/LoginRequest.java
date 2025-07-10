package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Login request message
 */
public class LoginRequest extends NetworkMessage {
    private final String username;
    private final String password;
    
    @JsonCreator
    public LoginRequest(@JsonProperty("username") String username,
                       @JsonProperty("password") String password) {
        super(MessageType.LOGIN_REQUEST);
        this.username = username;
        this.password = password;
    }
    
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
