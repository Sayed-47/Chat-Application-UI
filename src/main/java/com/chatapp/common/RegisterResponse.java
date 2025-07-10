package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Register response message
 */
public class RegisterResponse extends NetworkMessage {
    private final boolean success;
    private final String message;
    private final String qrCodeData; // For 2FA setup
    
    @JsonCreator
    public RegisterResponse(@JsonProperty("success") boolean success,
                           @JsonProperty("message") String message,
                           @JsonProperty("qrCodeData") String qrCodeData) {
        super(MessageType.REGISTER_RESPONSE);
        this.success = success;
        this.message = message;
        this.qrCodeData = qrCodeData;
    }
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getQrCodeData() { return qrCodeData; }
}
