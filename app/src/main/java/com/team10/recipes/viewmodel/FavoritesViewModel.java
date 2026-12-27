package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.team10.recipes.data.model.Recipe;
import com.team10.recipes.data.repository.FavoriteRepository;

import java.util.List;

public class FavoritesViewModel extends ViewModel {

    private final FavoriteRepository repository = new FavoriteRepository();

    // null while the state is not known yet
    private final MutableLiveData<Boolean> isFavorite = new MutableLiveData<>();
    private final MutableLiveData<List<Recipe>> favorites = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private String stateRecipeId;
    private boolean toggling = false;

    public LiveData<Boolean> getIsFavorite() {
        return isFavorite;
    }

    public LiveData<List<Recipe>> getFavorites() {
        return favorites;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void consumeError() {
        error.setValue(null);
    }

    public void loadFavoriteState(String recipeId) {
        stateRecipeId = recipeId;
        isFavorite.setValue(null);
        repository.isFavorite(recipeId, new FavoriteRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(@Nullable Boolean result) {
                // Ignore a late answer for a recipe that is no longer open
                if (recipeId.equals(stateRecipeId)) {
                    isFavorite.setValue(Boolean.TRUE.equals(result));
                }
            }

            @Override
            public void onError(String errorCode) {
                error.setValue(errorCode);
            }
        });
    }

    public void toggleFavorite(String recipeId) {
        Boolean current = isFavorite.getValue();
        if (current == null || toggling) {
            return;
        }
        toggling = true;
        FavoriteRepository.Callback<Void> callback = new FavoriteRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                toggling = false;
                if (recipeId.equals(stateRecipeId)) {
                    isFavorite.setValue(!current);
                }
            }

            @Override
            public void onError(String errorCode) {
                toggling = false;
                error.setValue(errorCode);
            }
        };
        if (current) {
            repository.removeFavorite(recipeId, callback);
        } else {
            repository.addFavorite(recipeId, callback);
        }
    }

    public void loadFavorites() {
        favorites.setValue(null);
        loading.setValue(true);
        repository.getFavoriteRecipes(new FavoriteRepository.Callback<List<Recipe>>() {
            @Override
            public void onSuccess(@Nullable List<Recipe> result) {
                loading.setValue(false);
                favorites.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                loading.setValue(false);
                error.setValue(errorCode);
            }
        });
    }
}