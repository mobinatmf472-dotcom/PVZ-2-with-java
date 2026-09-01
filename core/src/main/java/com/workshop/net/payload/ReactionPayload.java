package com.workshop.net.payload;


public class ReactionPayload {
    public static final String KIND_TEXT = "TEXT";
    public static final String KIND_EMOJI = "EMOJI";
    public static final String KIND_STICKER = "STICKER";

    public String kind;
    public String value;

    public ReactionPayload() {
    }

    public static ReactionPayload of(String kind, String value) {
        ReactionPayload payload = new ReactionPayload();
        payload.kind = kind;
        payload.value = value;
        return payload;
    }
}
