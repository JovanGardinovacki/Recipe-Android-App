package com.team10.recipes.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.team10.recipes.MainActivity;
import com.team10.recipes.R;
import com.team10.recipes.data.model.AppNotification;

// One place for showing Android system notifications and saving them in the database
public final class NotificationHelper {

    public static final String CHANNEL_REMINDERS = "reminders";
    public static final String CHANNEL_GENERAL = "general";

    public static final String EXTRA_TYPE = "notification_type";
    public static final String EXTRA_TARGET_TYPE = "notification_target_type";
    public static final String EXTRA_TARGET_ID = "notification_target_id";

    private NotificationHelper() {
    }

    // Called once when the app starts
    public static void createChannels(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        NotificationChannel reminders = new NotificationChannel(CHANNEL_REMINDERS,
                context.getString(R.string.channel_reminders), NotificationManager.IMPORTANCE_HIGH);
        reminders.setDescription(context.getString(R.string.channel_reminders_description));

        NotificationChannel general = new NotificationChannel(CHANNEL_GENERAL,
                context.getString(R.string.channel_general), NotificationManager.IMPORTANCE_DEFAULT);
        general.setDescription(context.getString(R.string.channel_general_description));

        manager.createNotificationChannel(reminders);
        manager.createNotificationChannel(general);
    }

    // Saves the notification for the current user and shows it on the phone
    public static void notify(Context context, String channelId, AppNotification notification) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance()
                    .collection("users").document(user.getUid())
                    .collection("notifications")
                    .add(notification);
        }
        show(context, channelId, notification);
    }

    // Only shows the notification on the phone, without saving it
    public static void show(Context context, String channelId, AppNotification notification) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra(EXTRA_TYPE, notification.getType());
        intent.putExtra(EXTRA_TARGET_TYPE, notification.getTargetType());
        intent.putExtra(EXTRA_TARGET_ID, notification.getTargetId());

        int requestCode = (int) System.currentTimeMillis();
        PendingIntent pendingIntent = PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_restaurant)
                .setContentTitle(notification.getTitle())
                .setContentText(notification.getMessage())
                .setStyle(new NotificationCompat.BigTextStyle().bigText(notification.getMessage()))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(requestCode, builder.build());
    }
}