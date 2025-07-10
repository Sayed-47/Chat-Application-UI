package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Two-factor authentication response message
 */
public class TwoFactorResponse extends NetworkMessage {
    private final boolean success;
    private final String message;
    
    @JsonCreator
    public TwoFactorResponse(@JsonProperty("success") boolean success,
                            @JsonProperty("message") String message) {
        super(MessageType.TWO_FACTOR_RESPONSE);
        this.success = success;
        this.message = message;
    }
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
