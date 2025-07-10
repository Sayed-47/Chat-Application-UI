package com.chatapp.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Base class for all network protocol messages
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = LoginRequest.class, name = "LOGIN_REQUEST"),
    @JsonSubTypes.Type(value = LoginResponse.class, name = "LOGIN_RESPONSE"),
    @JsonSubTypes.Type(value = RegisterRequest.class, name = "REGISTER_REQUEST"),
    @JsonSubTypes.Type(value = RegisterResponse.class, name = "REGISTER_RESPONSE"),
    @JsonSubTypes.Type(value = TwoFactorRequest.class, name = "TWO_FACTOR_REQUEST"),
    @JsonSubTypes.Type(value = TwoFactorResponse.class, name = "TWO_FACTOR_RESPONSE")
})
public abstract class NetworkMessage {
    
    public enum MessageType {
        LOGIN_REQUEST,
        LOGIN_RESPONSE,
        REGISTER_REQUEST,
        REGISTER_RESPONSE,
        CHAT_MESSAGE,
        JOIN_ROOM_REQUEST,
        JOIN_ROOM_RESPONSE,
        LEAVE_ROOM_REQUEST,
        USER_LIST_UPDATE,
        TWO_FACTOR_REQUEST,
        TWO_FACTOR_RESPONSE,
        ROOM_LIST_REQUEST,
        ROOM_LIST_RESPONSE,
        CREATE_ROOM_REQUEST,
        CREATE_ROOM_RESPONSE,
        DISCONNECT,
        HEARTBEAT
    }
    
    protected final MessageType type;
    
    @JsonCreator
    protected NetworkMessage(@JsonProperty("type") MessageType type) {
        this.type = type;
    }
    
    public MessageType getType() {
        return type;
    }
}
