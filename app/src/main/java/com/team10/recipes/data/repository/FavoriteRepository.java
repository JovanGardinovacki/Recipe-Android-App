package com.team10.recipes.data.repository;

import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.team10.recipes.data.model.Recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoriteRepository {

    private static final String USERS = "users";
    private static final String FAVORITES = "favorites";
    private static final String RECIPES = "recipes";

    public interface Callback<T> {
        void onSuccess(@Nullable T result);

        void onError(String errorCode);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    @Nullable
    private String currentUid() {
        FirebaseUser fu = auth.getCurrentUser();
        return fu == null ? null : fu.getUid();
    }

    private CollectionReference favorites(String uid) {
        return db.collection(USERS).document(uid).collection(FAVORITES);
    }

    public void isFavorite(String recipeId, Callback<Boolean> cb) {
        String uid = currentUid();
        if (uid == null) {
            cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        favorites(uid).document(recipeId).get()
                .addOnSuccessListener(doc -> cb.onSuccess(doc.exists()))
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    public void addFavorite(String recipeId, Callback<Void> cb) {
        String uid = currentUid();
        if (uid == null) {
            cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("recipeId", recipeId);
        data.put("addedAt", FieldValue.serverTimestamp());
        favorites(uid).document(recipeId).set(data)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    public void removeFavorite(String recipeId, Callback<Void> cb) {
        String uid = currentUid();
        if (uid == null) {
            cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        favorites(uid).document(recipeId).delete()
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    // Newest favorite first. Recipes that were deleted or removed are skipped.
    public void getFavoriteRecipes(Callback<List<Recipe>> cb) {
        String uid = currentUid();
        if (uid == null) {
            cb.onError(AuthRepository.ERR_USER_NOT_FOUND);
            return;
        }
        favorites(uid).orderBy("addedAt", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(snap -> {
                    List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
                    for (DocumentSnapshot favorite : snap.getDocuments()) {
                        tasks.add(db.collection(RECIPES).document(favorite.getId()).get());
                    }
                    Tasks.whenAllSuccess(tasks)
                            .addOnSuccessListener(results -> {
                                List<Recipe> recipes = new ArrayList<>();
                                for (Object result : results) {
                                    Recipe recipe = ((DocumentSnapshot) result).toObject(Recipe.class);
                                    if (recipe != null && !recipe.isRemoved()) {
                                        recipes.add(recipe);
                                    }
                                }
                                cb.onSuccess(recipes);
                            })
                            .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
                })
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }
}