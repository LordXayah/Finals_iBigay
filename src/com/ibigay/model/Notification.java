package com.ibigay.model;

public class Notification {
    private String notificationId;
    private String recipientId;
    private String message;
    private boolean read;
    private String createdAt;

    public Notification() {
    }

    public Notification(String notificationId, String recipientId, String message,
                        boolean read, String createdAt) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getRecipientId() { return recipientId; }
    public void setRecipientId(String recipientId) { this.recipientId = recipientId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}