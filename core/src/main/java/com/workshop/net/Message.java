package com.workshop.net;

import com.google.gson.Gson;

/**
 * «پاکت نامه»‌ای که بین کلاینت و سرور رد و بدل می‌شود.
 *   id      -> برای تطبیق درخواست و جواب؛ کلاینت می‌سازد، سرور در جواب برمی‌گرداند
 *   type    -> نوع پیام (enum)
 *   payload -> محتوا به صورت رشته (معمولاً JSON)
 */
public class Message {
    private static final Gson GSON = new Gson();

    public String id;
    public MessageType type;
    public String payload;

    // سازنده‌ی خالی برای Gson لازم است
    public Message() {
    }

    public Message(MessageType type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    /** ساخت پیام با محتوای دلخواه؛ آبجکت داده‌شده به JSON تبدیل می‌شود. */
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
