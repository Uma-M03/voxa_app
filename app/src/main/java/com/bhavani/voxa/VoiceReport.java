package com.bhavani.voxa;

import com.google.firebase.Timestamp;

// This class represents a voice report sent by a user
public class VoiceReport {

    private String audioUrl;   // URL of uploaded voice file
    private Timestamp timestamp; // When the report was sent
    private String senderId;   // User ID who sent
    private String receiverId; // Receiver, e.g., "ngo"

    // Empty constructor needed for Firebase
    public VoiceReport() {}

    // Constructor
    public VoiceReport(String audioUrl, Timestamp timestamp, String senderId, String receiverId) {
        this.audioUrl = audioUrl;
        this.timestamp = timestamp;
        this.senderId = senderId;
        this.receiverId = receiverId;
    }

    // Getters & Setters
    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }
}
