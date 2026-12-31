package com.team10.recipes.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.team10.recipes.R;
import com.team10.recipes.data.model.AppNotification;
import com.team10.recipes.data.model.ShoppingList;
import com.team10.recipes.util.NotificationHelper;

import java.util.Date;
import java.util.concurrent.TimeUnit;

// Runs once at the planned time of shopping and reminds the user about the list
public class ShoppingReminderWorker extends Worker {

    private static final String KEY_LIST_ID = "listId";

    public ShoppingReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    // One reminder per list; scheduling again replaces the old one
    public static void schedule(Context context, String listId, Date plannedAt) {
        long delay = Math.max(0, plannedAt.getTime() - System.currentTimeMillis());
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ShoppingReminderWorker.class)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(new Data.Builder().putString(KEY_LIST_ID, listId).build())
                .build();
        WorkManager.getInstance(context)
                .enqueueUniqueWork("shopping_reminder_" + listId, ExistingWorkPolicy.REPLACE, request);
    }

    @NonNull
    @Override
    public Result doWork() {
        String listId = getInputData().getString(KEY_LIST_ID);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (listId == null || user == null) {
            return Result.success();
        }

        DocumentReference ref = FirebaseFirestore.getInstance()
                .collection("users").document(user.getUid())
                .collection("shoppingLists").document(listId);
        try {
            DocumentSnapshot doc = Tasks.await(ref.get(), 30, TimeUnit.SECONDS);
            ShoppingList list = doc.toObject(ShoppingList.class);
            // Deleted, already finished or already reminded: nothing to do
            if (list == null || list.isArchived() || list.isReminderSent()) {
                return Result.success();
            }

            Context context = getApplicationContext();
            int left = list.getItems().size() - list.getPurchasedCount();
            String message = context.getResources().getQuantityString(
                    R.plurals.notification_shopping_message, left, list.getName(), left);
            NotificationHelper.notify(context, NotificationHelper.CHANNEL_REMINDERS,
                    new AppNotification(AppNotification.TYPE_SHOPPING_REMINDER,
                            context.getString(R.string.notification_shopping_title),
                            message, "SHOPPING_LIST", listId));
            ref.update("reminderSent", true);
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}