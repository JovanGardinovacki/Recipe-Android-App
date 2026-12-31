package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.data.repository.ShoppingListRepository;

import java.util.List;

// Active shopping lists (the archive is added in 11.2)
public class ShoppingListsViewModel extends ViewModel {

    private final ShoppingListRepository repository = new ShoppingListRepository();

    private final MutableLiveData<List<ShoppingList>> activeLists = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    // Id of a list that was just created, so the screen can open it
    private final MutableLiveData<String> createdListId = new MutableLiveData<>();

    @Nullable
    private ListenerRegistration activeRegistration;

    public LiveData<List<ShoppingList>> getActiveLists() {
        return activeLists;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<String> getCreatedListId() {
        return createdListId;
    }

    public void consumeError() {
        error.setValue(null);
    }

    public void consumeCreatedListId() {
        createdListId.setValue(null);
    }

    public void startActive() {
        if (activeRegistration != null) {
            return;
        }
        activeRegistration = repository.listen(false, new ShoppingListRepository.Callback<List<ShoppingList>>() {
            @Override
            public void onSuccess(@Nullable List<ShoppingList> result) {
                activeLists.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                error.setValue(errorCode);
            }
        });
    }

    public void create(ShoppingList list) {
        repository.create(list, new ShoppingListRepository.Callback<String>() {
            @Override
            public void onSuccess(@Nullable String result) {
                createdListId.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    @Override
    protected void onCleared() {
        if (activeRegistration != null) {
            activeRegistration.remove();
            activeRegistration = null;
        }
    }
}