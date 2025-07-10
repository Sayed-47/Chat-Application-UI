package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Two-factor authentication request message
 */
public class TwoFactorRequest extends NetworkMessage {
    private final String userId;
    private final String code;
    
    @JsonCreator
    public TwoFactorRequest(@JsonProperty("userId") String userId,
                           @JsonProperty("code") String code) {
        super(MessageType.TWO_FACTOR_REQUEST);
        this.userId = userId;
        this.code = code;
    }
    
    public String getUserId() { return userId; }
    public String getCode() { return code; }
}
