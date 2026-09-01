package com.workshop.net;

import com.google.gson.Gson;


public class Message {
    private static final Gson GSON = new Gson();

    public String id;
    public MessageType type;
    public String payload;


    public Message() {
    }

    public Message(MessageType type, String payload) {
        this.type = type;
        this.payload = payload;
    }


    public static Message of(MessageType type, Object payloadObject) {
        return new Message(type, payloadObject == null ? null : GSON.toJson(payloadObject));
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static Message fromJson(String json) {
        return GSON.fromJson(json, Message.class);
    }

    public <T> T payloadAs(Class<T> clazz) {
        return payload == null ? null : GSON.fromJson(payload, clazz);
    }
}
