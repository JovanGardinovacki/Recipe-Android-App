package com.team10.recipes.viewmodel;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.ListenerRegistration;
import com.team10.recipes.data.model.ShoppingItem;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.data.repository.ShoppingListRepository;

import java.util.ArrayList;
import java.util.List;

// One shopping list: every change saves the whole list document
public class ShoppingListDetailViewModel extends ViewModel {

    public static final String ERR_ALREADY_ON_LIST = "already_on_list";

    private final ShoppingListRepository repository = new ShoppingListRepository();

    private final MutableLiveData<ShoppingList> list = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    // true when the list was archived because everything was purchased
    private final MutableLiveData<Boolean> finished = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> archivedByUser = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> reactivated = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> deleted = new MutableLiveData<>(false);
    // Id of a new list made from this (archived) one
    private final MutableLiveData<String> createdFromId = new MutableLiveData<>();

    @Nullable
    private ListenerRegistration registration;

    public LiveData<ShoppingList> getList() {
        return list;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getFinished() {
        return finished;
    }

    public LiveData<Boolean> getArchivedByUser() {
        return archivedByUser;
    }

    public LiveData<Boolean> getReactivated() {
        return reactivated;
    }

    public LiveData<Boolean> getDeleted() {
        return deleted;
    }

    public LiveData<String> getCreatedFromId() {
        return createdFromId;
    }

    public void consumeError() {
        error.setValue(null);
    }

    public void consumeReactivated() {
        reactivated.setValue(false);
    }

    public void consumeCreatedFromId() {
        createdFromId.setValue(null);
    }

    public void start(String listId) {
        if (registration != null) {
            return;
        }
        registration = repository.listenOne(listId, new ShoppingListRepository.Callback<ShoppingList>() {
            @Override
            public void onSuccess(@Nullable ShoppingList result) {
                list.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                // The list was deleted on purpose, no error then
                if (!Boolean.TRUE.equals(deleted.getValue())) {
                    error.setValue(errorCode);
                }
            }
        });
    }

    public void togglePurchased(int position) {
        ShoppingList current = list.getValue();
        if (current == null || current.isArchived()
                || position < 0 || position >= current.getItems().size()) {
            return;
        }
        ShoppingItem item = current.getItems().get(position);
        item.setPurchased(!item.isPurchased());
        save(current);
    }

    public void markAllPurchased() {
        ShoppingList current = list.getValue();
        if (current == null || current.isArchived()) {
            return;
        }
        for (ShoppingItem item : current.getItems()) {
            item.setPurchased(true);
        }
        save(current);
    }

    // position -1 adds a new item, otherwise the item at that position is replaced
    public void saveItem(int position, ShoppingItem item) {
        ShoppingList current = list.getValue();
        if (current == null || current.isArchived()) {
            return;
        }
        List<ShoppingItem> items = new ArrayList<>(current.getItems());
        for (int i = 0; i < items.size(); i++) {
            if (i != position && items.get(i).getIngredientId() != null
                    && items.get(i).getIngredientId().equals(item.getIngredientId())) {
                error.setValue(ERR_ALREADY_ON_LIST);
                return;
            }
        }
        if (position < 0 || position >= items.size()) {
            items.add(item);
        } else {
            item.setPurchased(items.get(position).isPurchased());
            items.set(position, item);
        }
        current.setItems(items);
        save(current);
    }

    public void deleteItem(int position) {
        ShoppingList current = list.getValue();
        if (current == null || current.isArchived()
                || position < 0 || position >= current.getItems().size()) {
            return;
        }
        List<ShoppingItem> items = new ArrayList<>(current.getItems());
        items.remove(position);
        current.setItems(items);
        save(current);
    }

    // Manual archive, also when not everything is purchased
    public void archive() {
        ShoppingList current = list.getValue();
        if (current == null || current.isArchived()) {
            return;
        }
        repository.archive(current, new ShoppingListRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                archivedByUser.setValue(true);
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    public void reactivate() {
        ShoppingList current = list.getValue();
        if (current == null || !current.isArchived()) {
            return;
        }
        repository.reactivate(current, new ShoppingListRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                reactivated.setValue(true);
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
        list.setValue(current);
    }

    public void createFromThis() {
        ShoppingList current = list.getValue();
        if (current == null) {
            return;
        }
        repository.createFrom(current, current.getName(), new ShoppingListRepository.Callback<String>() {
            @Override
            public void onSuccess(@Nullable String result) {
                createdFromId.setValue(result);
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    public void deleteList() {
        ShoppingList current = list.getValue();
        if (current == null) {
            return;
        }
        deleted.setValue(true);
        repository.delete(current.getId(), new ShoppingListRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
    }

    private void save(ShoppingList current) {
        boolean wasArchived = current.isArchived();
        repository.save(current, new ShoppingListRepository.Callback<Void>() {
            @Override
            public void onSuccess(@Nullable Void result) {
                if (!wasArchived && current.isArchived()) {
                    finished.setValue(true);
                }
            }

            @Override
            public void onError(String errorCode) {
                error.postValue(errorCode);
            }
        });
        list.setValue(current);
    }

    @Override
    protected void onCleared() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}