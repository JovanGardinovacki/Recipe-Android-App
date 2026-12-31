package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.data.repository.ShoppingListRepository;

import java.util.List;

// Active shopping lists and the archive
public class ShoppingListsViewModel extends ViewModel {

    private final ShoppingListRepository repository = new ShoppingListRepository();

    private final MutableLiveData<List<ShoppingList>> activeLists = new MutableLiveData<>();
    private final MutableLiveData<List<ShoppingList>> archivedLists = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    // A list that was just created, so the screen can schedule its reminder and open it
    private final MutableLiveData<ShoppingList> createdList = new MutableLiveData<>();

    @Nullable
    private ListenerRegistration activeRegistration;
    @Nullable
    private ListenerRegistration archivedRegistration;

    public LiveData<List<ShoppingList>> getActiveLists() {
        return activeLists;
    }

    public LiveData<List<ShoppingList>> getArchivedLists() {
        return archivedLists;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<ShoppingList> getCreatedList() {
        return createdList;
    }

    public void consumeError() {
        error.setValue(null);
    }

    public void consumeCreatedList() {
        createdList.setValue(null);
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

    public void startArchived() {
        if (archivedRegistration != null) {
            return;
        }
        archivedRegistration = repository.listen(true, new ShoppingListRepository.Callback<List<ShoppingList>>() {
            @Override
            public void onSuccess(@Nullable List<ShoppingList> result) {
                archivedLists.setValue(result);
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
                list.setId(result);
                createdList.setValue(list);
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
        if (archivedRegistration != null) {
            archivedRegistration.remove();
            archivedRegistration = null;
        }
    }
}