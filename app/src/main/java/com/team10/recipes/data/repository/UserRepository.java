package com.team10.recipes.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.FirebaseFirestore;
import com.team10.recipes.data.model.User;

import java.util.HashMap;
import java.util.Map;

public class UserRepository {

    private static final String USERS = "users";

    public interface Callback<T> {
        void onSuccess(@Nullable T result);

        void onError(String errorCode);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getUser(String uid, Callback<User> cb) {
        db.collection(USERS).document(uid).get()
                .addOnSuccessListener(doc -> {
                    User user = doc.toObject(User.class);
                    if (user == null) {
                        cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
                    } else {
                        cb.onSuccess(user);
                    }
                })
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    public void updateProfile(String uid, @Nullable String bio, @Nullable String region,
                              Callback<Void> cb) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("bio", bio);
        updates.put("region", region);
        db.collection(USERS).document(uid).update(updates)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }
}