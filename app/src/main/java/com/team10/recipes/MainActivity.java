package com.team10.recipes;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.team10.recipes.data.repository.AuthRepository;
import com.team10.recipes.data.seed.IngredientSeeder;
import com.team10.recipes.ui.auth.AuthActivity;
import com.team10.recipes.util.NotificationHelper;
import com.team10.recipes.worker.ExpiryCheckWorker;

public class MainActivity extends AppCompatActivity {

    // Android 13+ asks the user before the app can show notifications.
    // The expiry check runs after the answer, so the first notifications are not lost.
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> ExpiryCheckWorker.schedule(this));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!new AuthRepository().isLoggedIn()) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        NavController navController = navHost.getNavController();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        NavigationUI.setupWithNavController(bottomNav, navController);

        NotificationHelper.createChannels(this);
        IngredientSeeder.seedIfEmpty();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            ExpiryCheckWorker.schedule(this);
        } else {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}