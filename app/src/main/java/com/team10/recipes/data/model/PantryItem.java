package com.team10.recipes.data.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Calendar;
import java.util.Date;

// Ingredient the user currently has at home, saved in users/{uid}/pantry
public class PantryItem {

    @DocumentId
    private String id;
    private String ingredientId;
    private String ingredientName; // copied from the catalog, so the list needs no extra reads
    private String brand;
    private Double quantity;
    private Unit unit;
    private Date expiryDate;
    private String barcode;        // filled in later by barcode scanning (10.1)
    private boolean expiryNotified; // set when the "expires in a week" notification was sent
    @ServerTimestamp
    private Date createdAt;

    public PantryItem() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIngredientId() { return ingredientId; }
    public void setIngredientId(String ingredientId) { this.ingredientId = ingredientId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }

    public Unit getUnit() { return unit; }
    public void setUnit(Unit unit) { this.unit = unit; }

    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public boolean isExpiryNotified() { return expiryNotified; }
    public void setExpiryNotified(boolean expiryNotified) { this.expiryNotified = expiryNotified; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    @Exclude
    public boolean isExpired() {
        return expiryDate != null && expiryDate.before(startOfToday());
    }

    // Expires today or in the next 7 days
    @Exclude
    public boolean isExpiringSoon() {
        if (expiryDate == null || isExpired()) {
            return false;
        }
        Calendar limit = Calendar.getInstance();
        limit.setTime(startOfToday());
        limit.add(Calendar.DAY_OF_YEAR, 8);
        return expiryDate.before(limit.getTime());
    }

    private static Date startOfToday() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return today.getTime();
    }
}