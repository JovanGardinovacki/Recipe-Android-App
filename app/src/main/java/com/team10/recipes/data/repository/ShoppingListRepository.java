package com.team10.recipes.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.team10.recipes.data.model.ShoppingItem;
import com.team10.recipes.data.model.ShoppingList;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Like the pantry, writes are saved locally at once and synced later, so we do not wait for the server
public class ShoppingListRepository {

    private static final String USERS = "users";
    private static final String SHOPPING_LISTS = "shoppingLists";

    public interface Callback<T> {
        void onSuccess(@Nullable T result);

        void onError(String errorCode);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Nullable
    private CollectionReference lists() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return null;
        }
        return db.collection(USERS).document(user.getUid()).collection(SHOPPING_LISTS);
    }

    // Live active (archived = false) or archived lists, newest first.
    // Sorted here and not in the query, so Firestore does not need an extra index.
    @Nullable
    public ListenerRegistration listen(boolean archived, Callback<List<ShoppingList>> cb) {
        CollectionReference lists = lists();
        if (lists == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return null;
        }
        return lists.whereEqualTo("archived", archived)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        cb.onError(AuthRepository.ERR_UNKNOWN);
                        return;
                    }
                    List<ShoppingList> result = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        result.add(doc.toObject(ShoppingList.class));
                    }
                    result.sort((a, b) -> {
                        Date da = archived ? a.getArchivedAt() : a.getCreatedAt();
                        Date dbDate = archived ? b.getArchivedAt() : b.getCreatedAt();
                        if (da == null) {
                            return -1; // just created, the server time is not there yet
                        }
                        if (dbDate == null) {
                            return 1;
                        }
                        return dbDate.compareTo(da);
                    });
                    cb.onSuccess(result);
                });
    }

    // One list, live (for the list screen)
    @Nullable
    public ListenerRegistration listenOne(String listId, Callback<ShoppingList> cb) {
        CollectionReference lists = lists();
        if (lists == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return null;
        }
        return lists.document(listId).addSnapshotListener((doc, error) -> {
            if (error != null || doc == null || !doc.exists()) {
                cb.onError(AuthRepository.ERR_UNKNOWN);
                return;
            }
            cb.onSuccess(doc.toObject(ShoppingList.class));
        });
    }

    public void create(ShoppingList list, Callback<String> cb) {
        CollectionReference lists = lists();
        if (lists == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        DocumentReference ref = lists.document();
        list.setArchived(false);
        list.setArchivedAt(null);
        list.setReminderSent(false);
        ref.set(list).addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(ref.getId());
    }

    // Saves the whole list. A non-permanent list whose items are all purchased goes to the archive.
    public void save(ShoppingList list, Callback<Void> cb) {
        CollectionReference lists = lists();
        if (lists == null || list.getId() == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        if (!list.isArchived() && !list.isPermanent() && list.isShoppingFinished()) {
            list.setArchived(true);
            list.setArchivedAt(new Date());
        }
        lists.document(list.getId()).set(list)
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(null);
    }

    public void archive(ShoppingList list, Callback<Void> cb) {
        list.setArchived(true);
        list.setArchivedAt(new Date());
        saveAsIs(list, cb);
    }

    public void reactivate(ShoppingList list, Callback<Void> cb) {
        list.setArchived(false);
        list.setArchivedAt(null);
        // A finished list would be archived again at once, so the items start over
        for (ShoppingItem item : list.getItems()) {
            item.setPurchased(false);
        }
        saveAsIs(list, cb);
    }

    // New active list with the same items, none of them purchased
    public void createFrom(ShoppingList old, String name, Callback<String> cb) {
        ShoppingList copy = new ShoppingList(name, null, old.isPermanent());
        List<ShoppingItem> items = new ArrayList<>();
        for (ShoppingItem item : old.getItems()) {
            items.add(item.copyNotPurchased());
        }
        copy.setItems(items);
        create(copy, cb);
    }

    public void delete(String listId, Callback<Void> cb) {
        CollectionReference lists = lists();
        if (lists == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        lists.document(listId).delete()
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(null);
    }

    private void saveAsIs(ShoppingList list, Callback<Void> cb) {
        CollectionReference lists = lists();
        if (lists == null || list.getId() == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        lists.document(list.getId()).set(list)
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(null);
    }
}