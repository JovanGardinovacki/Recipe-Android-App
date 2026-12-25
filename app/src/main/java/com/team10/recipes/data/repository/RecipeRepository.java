package com.team10.recipes.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.team10.recipes.data.model.Recipe;
import com.team10.recipes.data.model.RecipeStep;
import com.team10.recipes.data.model.User;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecipeRepository {

    public static final String ERR_RECIPE_NOT_FOUND = "RECIPE_NOT_FOUND";

    private static final String RECIPES = "recipes";
    private static final String USERS = "users";

    public interface Callback<T> {
        void onSuccess(@Nullable T result);

        void onError(String errorCode);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    // Creates the recipe and increases the author's published recipes count. Returns the new recipe id.
    public void createRecipe(Recipe recipe, Callback<String> cb) {
        FirebaseUser fu = auth.getCurrentUser();
        if (fu == null) {
            cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        DocumentReference userRef = db.collection(USERS).document(fu.getUid());
        userRef.get()
                .addOnSuccessListener(doc -> {
                    User author = doc.toObject(User.class);
                    if (author == null) {
                        cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
                        return;
                    }
                    recipe.setAuthorId(fu.getUid());
                    recipe.setAuthorUsername(author.getUsername());
                    // Copied now, so later region changes do not affect this recipe
                    recipe.setAuthorRegion(author.getRegion());
                    recipe.setAverageRating(0);
                    recipe.setRatingCount(0);
                    recipe.setRemoved(false);
                    prepareSteps(recipe);

                    DocumentReference recipeRef = db.collection(RECIPES).document();
                    WriteBatch batch = db.batch();
                    batch.set(recipeRef, recipe);
                    batch.update(userRef, "publishedRecipesCount", FieldValue.increment(1));
                    batch.commit()
                            .addOnSuccessListener(v -> cb.onSuccess(recipeRef.getId()))
                            .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
                })
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    public void getRecipe(String recipeId, Callback<Recipe> cb) {
        db.collection(RECIPES).document(recipeId).get()
                .addOnSuccessListener(doc -> {
                    Recipe recipe = doc.toObject(Recipe.class);
                    if (recipe == null || recipe.isRemoved()) {
                        cb.onError(ERR_RECIPE_NOT_FOUND);
                    } else {
                        cb.onSuccess(recipe);
                    }
                })
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    // Newest first
    public void getRecipesByAuthor(String authorId, Callback<List<Recipe>> cb) {
        db.collection(RECIPES)
                .whereEqualTo("authorId", authorId)
                .whereEqualTo("removed", false)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Recipe> recipes = snap.toObjects(Recipe.class);
                    Collections.sort(recipes, (x, y) -> {
                        Date dx = x.getPublishedAt();
                        Date dy = y.getPublishedAt();
                        if (dx == null && dy == null) return 0;
                        if (dx == null) return -1;
                        if (dy == null) return 1;
                        return dy.compareTo(dx);
                    });
                    cb.onSuccess(recipes);
                })
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    // Updates only the editable fields, so rating stats and author data are never overwritten
    public void updateRecipe(Recipe recipe, Callback<Void> cb) {
        if (recipe.getId() == null) {
            cb.onError(ERR_RECIPE_NOT_FOUND);
            return;
        }
        prepareSteps(recipe);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", recipe.getName());
        updates.put("servings", recipe.getServings());
        updates.put("totalTimeMinutes", recipe.getTotalTimeMinutes());
        updates.put("mainPhoto", recipe.getMainPhoto());
        updates.put("additionalPhotos", recipe.getAdditionalPhotos());
        updates.put("video", recipe.getVideo());
        updates.put("story", recipe.getStory());
        updates.put("originCountry", recipe.getOriginCountry());
        updates.put("originRegion", recipe.getOriginRegion());
        updates.put("originCity", recipe.getOriginCity());
        updates.put("modificationNote", recipe.getModificationNote());
        updates.put("steps", recipe.getSteps());
        updates.put("ingredients", recipe.getIngredients());
        updates.put("dishTypeId", recipe.getDishTypeId());
        updates.put("mealTypeIds", recipe.getMealTypeIds());
        updates.put("dietTypeIds", recipe.getDietTypeIds());
        updates.put("allergenIds", recipe.getAllergenIds());

        db.collection(RECIPES).document(recipe.getId()).update(updates)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    // Deletes the recipe and decreases the author's published recipes count
    public void deleteRecipe(Recipe recipe, Callback<Void> cb) {
        if (recipe.getId() == null || recipe.getAuthorId() == null) {
            cb.onError(ERR_RECIPE_NOT_FOUND);
            return;
        }
        WriteBatch batch = db.batch();
        batch.delete(db.collection(RECIPES).document(recipe.getId()));
        batch.update(db.collection(USERS).document(recipe.getAuthorId()),
                "publishedRecipesCount", FieldValue.increment(-1));
        batch.commit()
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    // Numbers the steps in order and calculates the total preparation time
    private void prepareSteps(Recipe recipe) {
        int total = 0;
        int number = 1;
        for (RecipeStep step : recipe.getSteps()) {
            step.setStepNumber(number++);
            if (step.getDurationMinutes() != null) {
                total += step.getDurationMinutes();
            }
        }
        recipe.setTotalTimeMinutes(total);
    }
}