package com.team10.recipes.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.team10.recipes.data.model.PantryItem;

import java.util.ArrayList;
import java.util.List;

// Firestore keeps a local copy of the data: changes are saved on the phone right away
// and sent to the server when the internet is back, so nothing is lost offline.
public class PantryRepository {

    private static final String USERS = "users";
    private static final String PANTRY = "pantry";

    public interface Callback<T> {
        void onSuccess(@Nullable T result);

        void onError(String errorCode);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Nullable
    private CollectionReference pantry() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return null;
        }
        return db.collection(USERS).document(user.getUid()).collection(PANTRY);
    }

    // Live list: called again every time an item is added, changed or deleted,
    // also offline (from the local copy)
    @Nullable
    public ListenerRegistration listen(Callback<List<PantryItem>> cb) {
        CollectionReference pantry = pantry();
        if (pantry == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return null;
        }
        return pantry.orderBy("ingredientName", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null) {
                        cb.onError(AuthRepository.ERR_UNKNOWN);
                        return;
                    }
                    List<PantryItem> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        items.add(doc.toObject(PantryItem.class));
                    }
                    cb.onSuccess(items);
                });
    }

    // Offline the write is saved locally at once, so we do not wait for the server
    public void add(PantryItem item, Callback<String> cb) {
        CollectionReference pantry = pantry();
        if (pantry == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        DocumentReference ref = pantry.document();
        item.setExpiryNotified(false);
        ref.set(item).addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(ref.getId());
    }

    public void update(PantryItem item, Callback<Void> cb) {
        CollectionReference pantry = pantry();
        if (pantry == null || item.getId() == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        // A new expiry date should get a new reminder
        item.setExpiryNotified(false);
        pantry.document(item.getId()).set(item)
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(null);
    }

    public void delete(String itemId, Callback<Void> cb) {
        CollectionReference pantry = pantry();
        if (pantry == null) {
            cb.onError(AuthRepository.ERR_UNKNOWN);
            return;
        }
        pantry.document(itemId).delete()
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
        cb.onSuccess(null);
    }
}