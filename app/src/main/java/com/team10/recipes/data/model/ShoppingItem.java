package com.team10.recipes.data.model;

// One ingredient on a shopping list (saved inside the list document)
public class ShoppingItem {

    private String ingredientId;
    private String ingredientName;
    private Double quantity;
    private Unit unit;
    private boolean purchased;

    public ShoppingItem() {
    }

    public ShoppingItem(String ingredientId, String ingredientName, Double quantity, Unit unit) {
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.quantity = quantity;
        this.unit = unit;
        this.purchased = false;
    }

    // Copy, used when a new list is made from an archived one
    public ShoppingItem copyNotPurchased() {
        return new ShoppingItem(ingredientId, ingredientName, quantity, unit);
    }

    public String getIngredientId() { return ingredientId; }
    public void setIngredientId(String ingredientId) { this.ingredientId = ingredientId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }

    public Unit getUnit() { return unit; }
    public void setUnit(Unit unit) { this.unit = unit; }

    public boolean isPurchased() { return purchased; }
    public void setPurchased(boolean purchased) { this.purchased = purchased; }
}