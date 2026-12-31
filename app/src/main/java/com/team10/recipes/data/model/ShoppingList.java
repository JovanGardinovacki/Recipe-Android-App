package com.team10.recipes.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Shopping list saved in users/{uid}/shoppingLists, with its items inside
public class ShoppingList {

    @DocumentId
    private String id;
    private String name;
    @ServerTimestamp
    private Date createdAt;
    private Date plannedAt;         // optional planned date and time of shopping (reminder)
    private boolean permanent;      // permanent lists are never archived automatically
    private boolean archived;
    private Date archivedAt;
    private boolean reminderSent;
    private List<ShoppingItem> items = new ArrayList<>();

    public ShoppingList() {
    }

    public ShoppingList(String name, Date plannedAt, boolean permanent) {
        this.name = name;
        this.plannedAt = plannedAt;
        this.permanent = permanent;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getPlannedAt() { return plannedAt; }
    public void setPlannedAt(Date plannedAt) { this.plannedAt = plannedAt; }

    public boolean isPermanent() { return permanent; }
    public void setPermanent(boolean permanent) { this.permanent = permanent; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public Date getArchivedAt() { return archivedAt; }
    public void setArchivedAt(Date archivedAt) { this.archivedAt = archivedAt; }

    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }

    public List<ShoppingItem> getItems() { return items; }
    public void setItems(List<ShoppingItem> items) { this.items = items; }

    @Exclude
    public int getPurchasedCount() {
        int count = 0;
        for (ShoppingItem item : items) {
            if (item.isPurchased()) {
                count++;
            }
        }
        return count;
    }

    // Shopping is finished when the list has items and all of them are purchased
    @Exclude
    public boolean isShoppingFinished() {
        return !items.isEmpty() && getPurchasedCount() == items.size();
    }
}