package com.team10.recipes.data.repository;

import androidx.annotation.Nullable;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.team10.recipes.data.model.Ingredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class IngredientRepository {

    public static final String INGREDIENTS = "ingredients";

    public interface Callback<T> {
        void onSuccess(@Nullable T result);

        void onError(String errorCode);
    }

    // The catalog rarely changes, so it is loaded once per app run
    private static List<Ingredient> cache;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getAll(Callback<List<Ingredient>> cb) {
        if (cache != null) {
            cb.onSuccess(cache);
            return;
        }
        db.collection(INGREDIENTS).orderBy("name").get()
                .addOnSuccessListener(snapshot -> {
                    List<Ingredient> result = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        result.add(doc.toObject(Ingredient.class));
                    }
                    cache = Collections.unmodifiableList(result);
                    cb.onSuccess(cache);
                })
                .addOnFailureListener(e -> cb.onError(AuthRepository.ERR_UNKNOWN));
    }

    @Nullable
    public static Ingredient findCached(String ingredientId) {
        if (cache == null || ingredientId == null) {
            return null;
        }
        for (Ingredient ingredient : cache) {
            if (ingredientId.equals(ingredient.getId())) {
                return ingredient;
            }
        }
        return null;
    }

    public static void clearCache() {
        cache = null;
    }
}