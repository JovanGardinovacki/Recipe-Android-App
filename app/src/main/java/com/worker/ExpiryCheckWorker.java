package com.team10.recipes.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.team10.recipes.R;
import com.team10.recipes.data.model.AppNotification;
import com.team10.recipes.data.model.PantryItem;
import com.team10.recipes.util.NotificationHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

// Once a day: sends a notification for every pantry item that expires in the next 7 days.
// Every item gets the notification only once (expiryNotified).
public class ExpiryCheckWorker extends Worker {

    private static final String DAILY_WORK = "expiry_check_daily";
    private static final String NOW_WORK = "expiry_check_now";

    public ExpiryCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    // Daily check, plus one check right away when the app opens (useful for the demo)
    public static void schedule(Context context) {
        WorkManager workManager = WorkManager.getInstance(context);
        PeriodicWorkRequest daily =
                new PeriodicWorkRequest.Builder(ExpiryCheckWorker.class, 1, TimeUnit.DAYS).build();
        workManager.enqueueUniquePeriodicWork(DAILY_WORK, ExistingPeriodicWorkPolicy.KEEP, daily);
        workManager.enqueueUniqueWork(NOW_WORK, ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequest.from(ExpiryCheckWorker.class));
    }

    @NonNull
    @Override
    public Result doWork() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return Result.success();
        }

        CollectionReference pantry = FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid()).collection("pantry");

        Calendar limit = Calendar.getInstance();
        limit.add(Calendar.DAY_OF_YEAR, 7);
        limit.set(Calendar.HOUR_OF_DAY, 23);
        limit.set(Calendar.MINUTE, 59);

        try {
            // A worker runs in the background, so it may wait for Firestore here
            QuerySnapshot snapshot = Tasks.await(
                    pantry.whereLessThanOrEqualTo("expiryDate", limit.getTime()).get(),
                    30, TimeUnit.SECONDS);

            Context context = getApplicationContext();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy.", Locale.getDefault());

            for (QueryDocumentSnapshot doc : snapshot) {
                PantryItem item = doc.toObject(PantryItem.class);
                if (item.isExpiryNotified() || item.isExpired() || item.getExpiryDate() == null) {
                    continue;
                }
                String message = context.getString(R.string.notification_expiry_message,
                        item.getIngredientName(), dateFormat.format(item.getExpiryDate()));
                NotificationHelper.notify(context, NotificationHelper.CHANNEL_REMINDERS,
                        new AppNotification(AppNotification.TYPE_INGREDIENT_EXPIRY,
                                context.getString(R.string.notification_expiry_title),
                                message, "PANTRY_ITEM", item.getId()));
                pantry.document(item.getId()).update("expiryNotified", true);
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}