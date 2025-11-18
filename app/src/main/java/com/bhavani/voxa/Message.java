package com.bhavani.voxa;

import com.google.firebase.Timestamp;

public class Message {
    private String text;       // text message
    private String sender;     // "user", "ngo", "police"
    private String receiver;   // receiver ID or type
    private Timestamp timestamp;
    private String audioUrl;   // optional, for voice messages

    // 🔹 Empty constructor for Firestore
    public Message() {}

    // 🔹 Constructor for text messages
    public Message(String text, String sender, String receiver, Timestamp timestamp) {
        this.text = text;
        this.sender = sender;
        this.receiver = receiver;
        this.timestamp = timestamp;
        this.audioUrl = null; // no audio
    }

    // 🔹 Constructor for audio messages
    public Message(String text, String sender, String receiver, Timestamp timestamp, String audioUrl) {
        this.text = text;
        this.sender = sender;
        this.receiver = receiver;
        this.timestamp = timestamp;
        this.audioUrl = audioUrl;
    }

    // 🔹 Getters & Setters
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }
}
