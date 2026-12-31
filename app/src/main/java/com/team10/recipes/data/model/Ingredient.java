package com.team10.recipes.data.model;

import com.google.firebase.firestore.DocumentId;

import java.util.ArrayList;
import java.util.List;

// Predefined ingredient that users choose from (pantry, shopping lists, search)
public class Ingredient {

    @DocumentId
    private String id;
    private String name;
    private String categoryId;
    private List<String> allergenIds = new ArrayList<>();

    public Ingredient() {
    }

    public Ingredient(String name, String categoryId, List<String> allergenIds) {
        this.name = name;
        this.categoryId = categoryId;
        this.allergenIds = allergenIds;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public List<String> getAllergenIds() { return allergenIds; }
    public void setAllergenIds(List<String> allergenIds) { this.allergenIds = allergenIds; }

    // Shown in dropdowns with filtering by name
    @Override
    public String toString() {
        return name;
    }
}