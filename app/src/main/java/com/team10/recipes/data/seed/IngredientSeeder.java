package com.team10.recipes.data.seed;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.team10.recipes.data.model.Ingredient;
import com.team10.recipes.data.repository.IngredientRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Fills the ingredient catalog with test data the first time the app runs on an empty database.
// Document ids are fixed, so running it again never creates duplicates.
public final class IngredientSeeder {

    private IngredientSeeder() {
    }

    public static void seedIfEmpty() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(IngredientRepository.INGREDIENTS).limit(1).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        seed(db);
                    }
                });
    }

    private static void seed(FirebaseFirestore db) {
        WriteBatch batch = db.batch();
        add(batch, db, "flour", "Wheat flour", "grains", "gluten");
        add(batch, db, "pasta", "Pasta", "grains", "gluten");
        add(batch, db, "rice", "Rice", "grains");
        add(batch, db, "bread", "Bread", "grains", "gluten");
        add(batch, db, "oats", "Oats", "grains", "gluten");
        add(batch, db, "milk", "Milk", "dairy", "milk");
        add(batch, db, "butter", "Butter", "dairy", "milk");
        add(batch, db, "cheese", "Cheese", "dairy", "milk");
        add(batch, db, "yogurt", "Yogurt", "dairy", "milk");
        add(batch, db, "cream", "Cooking cream", "dairy", "milk");
        add(batch, db, "eggs", "Eggs", "eggs", "eggs");
        add(batch, db, "chicken", "Chicken breast", "meat");
        add(batch, db, "beef", "Beef", "meat");
        add(batch, db, "pork", "Pork", "meat");
        add(batch, db, "salmon", "Salmon", "fish", "fish");
        add(batch, db, "tuna", "Tuna", "fish", "fish");
        add(batch, db, "tomato", "Tomato", "vegetables");
        add(batch, db, "potato", "Potato", "vegetables");
        add(batch, db, "onion", "Onion", "vegetables");
        add(batch, db, "garlic", "Garlic", "vegetables");
        add(batch, db, "carrot", "Carrot", "vegetables");
        add(batch, db, "pepper", "Bell pepper", "vegetables");
        add(batch, db, "zucchini", "Zucchini", "vegetables");
        add(batch, db, "spinach", "Spinach", "vegetables");
        add(batch, db, "apple", "Apple", "fruit");
        add(batch, db, "banana", "Banana", "fruit");
        add(batch, db, "lemon", "Lemon", "fruit");
        add(batch, db, "beans", "Beans", "legumes");
        add(batch, db, "lentils", "Lentils", "legumes");
        add(batch, db, "tofu", "Tofu", "legumes", "soy");
        add(batch, db, "walnuts", "Walnuts", "nuts", "nuts");
        add(batch, db, "peanuts", "Peanuts", "nuts", "peanuts");
        add(batch, db, "sesame", "Sesame seeds", "nuts", "sesame");
        add(batch, db, "olive_oil", "Olive oil", "oils");
        add(batch, db, "sunflower_oil", "Sunflower oil", "oils");
        add(batch, db, "salt", "Salt", "spices");
        add(batch, db, "black_pepper", "Black pepper", "spices");
        add(batch, db, "paprika", "Paprika", "spices");
        add(batch, db, "basil", "Basil", "spices");
        add(batch, db, "sugar", "Sugar", "spices");
        batch.commit().addOnSuccessListener(v -> IngredientRepository.clearCache());
    }

    private static void add(WriteBatch batch, FirebaseFirestore db, String id, String name,
                            String categoryId, String... allergenIds) {
        List<String> allergens = new ArrayList<>(Arrays.asList(allergenIds));
        batch.set(db.collection(IngredientRepository.INGREDIENTS).document(id),
                new Ingredient(name, categoryId, allergens));
    }
}