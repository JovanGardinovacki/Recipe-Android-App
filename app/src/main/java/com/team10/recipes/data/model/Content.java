package com.team10.recipes.data.model;

import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

// Base for everything that can be reported (recipe, comment, photo)
public abstract class Content {

    @ServerTimestamp
    private Date publishedAt;

    private boolean removed;

    public Content() {
    }

    public Date getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Date publishedAt) { this.publishedAt = publishedAt; }

    public boolean isRemoved() { return removed; }
    public void setRemoved(boolean removed) { this.removed = removed; }
}