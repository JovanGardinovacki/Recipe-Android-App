package com.team10.recipes.data.model;

import com.google.firebase.firestore.DocumentId;

import java.util.ArrayList;
import java.util.List;

public class Recipe extends Content {

    @DocumentId
    private String id;

    private String name;
    private int servings;
    private int totalTimeMinutes; // sum of step durations, calculated on save
    private String mainPhoto;
    private List<String> additionalPhotos = new ArrayList<>();
    private String video;
    private String story;

    // Origin (all optional)
    private String originCountry;
    private String originRegion;
    private String originCity;

    // Author's region at the time of publishing, later region changes do not affect it
    private String authorRegion;

    private String authorId;
    private String authorUsername;

    // Set only for modified recipes
    private String originalRecipeId;
    private String originalRecipeName;
    private String modificationNote;

    private double averageRating;
    private int ratingCount;

    private List<RecipeStep> steps = new ArrayList<>();
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    private String dishTypeId;
    private List<String> mealTypeIds = new ArrayList<>();
    private List<String> dietTypeIds = new ArrayList<>();
    private List<String> allergenIds = new ArrayList<>(); // calculated from ingredients on save

    public Recipe() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }

    public int getTotalTimeMinutes() { return totalTimeMinutes; }
    public void setTotalTimeMinutes(int totalTimeMinutes) { this.totalTimeMinutes = totalTimeMinutes; }

    public String getMainPhoto() { return mainPhoto; }
    public void setMainPhoto(String mainPhoto) { this.mainPhoto = mainPhoto; }

    public List<String> getAdditionalPhotos() { return additionalPhotos; }
    public void setAdditionalPhotos(List<String> additionalPhotos) { this.additionalPhotos = additionalPhotos; }

    public String getVideo() { return video; }
    public void setVideo(String video) { this.video = video; }

    public String getStory() { return story; }
    public void setStory(String story) { this.story = story; }

    public String getOriginCountry() { return originCountry; }
    public void setOriginCountry(String originCountry) { this.originCountry = originCountry; }

    public String getOriginRegion() { return originRegion; }
    public void setOriginRegion(String originRegion) { this.originRegion = originRegion; }

    public String getOriginCity() { return originCity; }
    public void setOriginCity(String originCity) { this.originCity = originCity; }

    public String getAuthorRegion() { return authorRegion; }
    public void setAuthorRegion(String authorRegion) { this.authorRegion = authorRegion; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }

    public String getOriginalRecipeId() { return originalRecipeId; }
    public void setOriginalRecipeId(String originalRecipeId) { this.originalRecipeId = originalRecipeId; }

    public String getOriginalRecipeName() { return originalRecipeName; }
    public void setOriginalRecipeName(String originalRecipeName) { this.originalRecipeName = originalRecipeName; }

    public String getModificationNote() { return modificationNote; }
    public void setModificationNote(String modificationNote) { this.modificationNote = modificationNote; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }

    public List<RecipeStep> getSteps() { return steps; }
    public void setSteps(List<RecipeStep> steps) { this.steps = steps; }

    public List<RecipeIngredient> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredient> ingredients) { this.ingredients = ingredients; }

    public String getDishTypeId() { return dishTypeId; }
    public void setDishTypeId(String dishTypeId) { this.dishTypeId = dishTypeId; }

    public List<String> getMealTypeIds() { return mealTypeIds; }
    public void setMealTypeIds(List<String> mealTypeIds) { this.mealTypeIds = mealTypeIds; }

    public List<String> getDietTypeIds() { return dietTypeIds; }
    public void setDietTypeIds(List<String> dietTypeIds) { this.dietTypeIds = dietTypeIds; }

    public List<String> getAllergenIds() { return allergenIds; }
    public void setAllergenIds(List<String> allergenIds) { this.allergenIds = allergenIds; }
}