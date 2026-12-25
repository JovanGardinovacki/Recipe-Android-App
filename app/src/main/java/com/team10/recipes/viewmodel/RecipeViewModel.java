package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.team10.recipes.data.model.Recipe;
import com.team10.recipes.data.model.RecipeStep;
import com.team10.recipes.data.repository.AuthRepository;
import com.team10.recipes.data.repository.RecipeRepository;

import java.util.List;

public class RecipeViewModel extends ViewModel {

    // Validation error codes
    public static final String ERR_NAME_REQUIRED = "NAME_REQUIRED";
    public static final String ERR_INVALID_SERVINGS = "INVALID_SERVINGS";
    public static final String ERR_TYPES_REQUIRED = "TYPES_REQUIRED";
    public static final String ERR_NO_INGREDIENTS = "NO_INGREDIENTS";
    public static final String ERR_NO_STEPS = "NO_STEPS";
    public static final String ERR_STEP_DURATION_REQUIRED = "STEP_DURATION_REQUIRED";
    public static final String ERR_NOT_AUTHOR = "NOT_AUTHOR";

    private final RecipeRepository repository = new RecipeRepository();
    private final AuthRepository authRepository = new AuthRepository();

    private final MutableLiveData<Recipe> recipe = new MutableLiveData<>();
    private final MutableLiveData<List<Recipe>> userRecipes = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saved = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> deleted = new MutableLiveData<>(false);

    public LiveData<Recipe> getRecipe() {
        return recipe;
    }

    public LiveData<List<Recipe>> getUserRecipes() {
        return userRecipes;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getSaved() {
        return saved;
    }

    public LiveData<Boolean> getDeleted() {
        return deleted;
    }

    public void consumeError() {
        error.setValue(null);
    }

    public void consumeSaved() {
        saved.setValue(false);
    }

    public void consumeDeleted() {
        deleted.setValue(false);
    }

    public void clearRecipe() {
        recipe.setValue(null);
    }

    public boolean isAuthor(@Nullable Recipe r) {
        FirebaseUser fu = authRepository.getCurrentFirebaseUser();
        return r != null && fu != null && fu.getUid().equals(r.getAuthorId());
    }

    public void loadRecipe(String recipeId) {
        loading.setValue(true);
        repository.getRecipe(recipeId, new RecipeRepository.Callback<Recipe>() {
            @Override
            public void onSuccess(@Nullable Recipe result) {
                loading.setValue(false);
                recipe.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }

    public void loadUserRecipes(String userId) {
        userRecipes.setValue(null);
        loading.setValue(true);
        repository.getRecipesByAuthor(userId, new RecipeRepository.Callback<List<Recipe>>() {
            @Override
            public void onSuccess(@Nullable List<Recipe> result) {
                loading.setValue(false);
                userRecipes.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }

    public void createRecipe(Recipe newRecipe) {
        String validationError = validate(newRecipe);
        if (validationError != null) {
            error.setValue(validationError);
            return;
        }
        loading.setValue(true);
        repository.createRecipe(newRecipe, new RecipeRepository.Callback<String>() {
            @Override
            public void onSuccess(@Nullable String recipeId) {
                loading.setValue(false);
                saved.setValue(true);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }

    public void updateRecipe(Recipe edited) {
        if (!isAuthor(edited)) {
            error.setValue(ERR_NOT_AUTHOR);
            return;
        }
        String validationError = validate(edited);
        if (validationError != null) {
            error.setValue(validationError);
            return;
        }
        loading.setValue(true);
        repository.updateRecipe(edited, new RecipeRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                loading.setValue(false);
                recipe.setValue(edited);
                saved.setValue(true);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }

    public void deleteRecipe(Recipe toDelete) {
        if (!isAuthor(toDelete)) {
            error.setValue(ERR_NOT_AUTHOR);
            return;
        }
        loading.setValue(true);
        repository.deleteRecipe(toDelete, new RecipeRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                loading.setValue(false);
                recipe.setValue(null);
                deleted.setValue(true);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }

    // Returns an error code, or null if the recipe is valid
    @Nullable
    private String validate(Recipe r) {
        if (r.getName() == null || r.getName().trim().isEmpty()) {
            return ERR_NAME_REQUIRED;
        }
        if (r.getServings() <= 0) {
            return ERR_INVALID_SERVINGS;
        }
        if (r.getDishTypeId() == null
                || r.getMealTypeIds().isEmpty()
                || r.getDietTypeIds().isEmpty()) {
            return ERR_TYPES_REQUIRED;
        }
        if (r.getIngredients().isEmpty()) {
            return ERR_NO_INGREDIENTS;
        }
        if (r.getSteps().isEmpty()) {
            return ERR_NO_STEPS;
        }
        for (RecipeStep step : r.getSteps()) {
            if (step.getPrepType() != null && step.getPrepType().requiresDuration()
                    && (step.getDurationMinutes() == null || step.getDurationMinutes() <= 0)) {
                return ERR_STEP_DURATION_REQUIRED;
            }
        }
        return null;
    }
}