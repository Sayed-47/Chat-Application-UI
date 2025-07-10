package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Register request message
 */
public class RegisterRequest extends NetworkMessage {
    private final String username;
    private final String fullName;
    private final String password;
    private final String email;
    
    @JsonCreator
    public RegisterRequest(@JsonProperty("username") String username,
                          @JsonProperty("fullName") String fullName,
                          @JsonProperty("password") String password,
                          @JsonProperty("email") String email) {
        super(MessageType.REGISTER_REQUEST);
        this.username = username;
        this.fullName = fullName;
        this.password = password;
        this.email = email;
    }
    
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
}
