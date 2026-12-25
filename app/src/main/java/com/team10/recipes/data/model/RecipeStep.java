package com.team10.recipes.data.model;

import java.util.ArrayList;
import java.util.List;

public class RecipeStep {

    private int stepNumber;
    private String title;
    private String description;
    private List<String> photos = new ArrayList<>();
    private PrepType prepType;
    private Integer durationMinutes; // null when not applicable

    public RecipeStep() {
    }

    public int getStepNumber() { return stepNumber; }
    public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getPhotos() { return photos; }
    public void setPhotos(List<String> photos) { this.photos = photos; }

    public PrepType getPrepType() { return prepType; }
    public void setPrepType(PrepType prepType) { this.prepType = prepType; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
}