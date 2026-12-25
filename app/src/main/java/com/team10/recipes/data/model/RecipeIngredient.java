package com.team10.recipes.data.model;

public class RecipeIngredient {

    private String ingredientId;
    private String ingredientName; // copied from the ingredient, so lists do not need extra reads
    private Double quantity;       // null for "salt to taste" style ingredients
    private Unit unit;

    public RecipeIngredient() {
    }

    public String getIngredientId() { return ingredientId; }
    public void setIngredientId(String ingredientId) { this.ingredientId = ingredientId; }

    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }

    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }

    public Unit getUnit() { return unit; }
    public void setUnit(Unit unit) { this.unit = unit; }
}