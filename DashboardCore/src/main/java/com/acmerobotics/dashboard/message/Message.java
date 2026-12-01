package com.acmerobotics.dashboard.message;

import com.google.gson.Gson;

/** Class for representing dashboard messages. */
public class Message {
    private MessageType type;
    private transient String json;

    /**
     * Creates a message.
     *
     * @param type message type
     */
    public Message(MessageType type) {
        this.type = type;
    }

    /** The message as JSON, serialized once however many clients it goes to. */
    public String toJson(Gson gson) {
        if (json == null) {
            json = gson.toJson(this);
        }
        return json;
    }

    /** Returns the message type. */
    public MessageType getType() {
        return type;
    }
}
