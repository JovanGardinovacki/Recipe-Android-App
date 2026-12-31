package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.team10.recipes.data.model.PantryItem;
import com.team10.recipes.data.repository.PantryRepository;

import java.util.List;

public class PantryViewModel extends ViewModel {

    private final PantryRepository repository = new PantryRepository();

    private final MutableLiveData<List<PantryItem>> items = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    @Nullable
    private ListenerRegistration registration;

    public LiveData<List<PantryItem>> getItems() {
        return items;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void consumeError() {
        error.setValue(null);
    }

    // Starts listening once; the list then updates by itself
    public void start() {
        if (registration != null) {
            return;
        }
        registration = repository.listen(new PantryRepository.Callback<List<PantryItem>>() {
            @Override
            public void onSuccess(@Nullable List<PantryItem> result) {
                items.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                error.setValue(errorCode);
            }
        });
    }

    public void add(PantryItem item) {
        repository.add(item, new PantryRepository.Callback<String>() {
            @Override
            public void onSuccess(@Nullable String result) {
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    public void update(PantryItem item) {
        repository.update(item, new PantryRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    public void delete(PantryItem item) {
        repository.delete(item.getId(), new PantryRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    @Override
    protected void onCleared() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}