package com.team10.recipes.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

// Notification saved in users/{uid}/notifications, so the user can open it later
public class AppNotification {

    public static final String TYPE_INGREDIENT_EXPIRY = "INGREDIENT_EXPIRY";
    public static final String TYPE_SHOPPING_REMINDER = "SHOPPING_REMINDER";
    public static final String TYPE_REPORT_STATUS = "REPORT_STATUS";
    public static final String TYPE_CATEGORY_SUGGESTION = "CATEGORY_SUGGESTION";
    public static final String TYPE_TIMER = "TIMER";

    @DocumentId
    private String id;
    private String type;
    private String title;
    private String message;
    // What the notification opens, e.g. a pantry item or a shopping list
    private String targetType;
    private String targetId;
    private boolean read;
    @ServerTimestamp
    private Date createdAt;

    public AppNotification() {
    }

    public AppNotification(String type, String title, String message,
                           String targetType, String targetId) {
        this.type = type;
        this.title = title;
        this.message = message;
        this.targetType = targetType;
        this.targetId = targetId;
        this.read = false;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}