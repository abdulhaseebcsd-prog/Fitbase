package com.example.fitbase;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class WaterReminderReceiver extends BroadcastReceiver {

    // This is the ID used to group notifications under a specific channel
    private static final String CHANNEL_ID = "water_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Set the default system notification sound
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        // If the device is running Android 8.0 (Oreo) or higher, we need to create a notification channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,                // Channel ID
                    "Water Reminder",          // Channel Name shown in settings
                    NotificationManager.IMPORTANCE_HIGH // Importance level: high = heads-up notification
            );

            // Register the channel with the system
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }

        // Build the actual notification that will appear on the user's device
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_water_reminder)       // Small icon shown in the status bar
                .setContentTitle("Drink Water Reminder")          // Title of the notification
                .setContentText("Time to drink water!")           // Main message
                .setSound(soundUri)                               // Set sound
                .setPriority(NotificationCompat.PRIORITY_HIGH)    // High priority for heads-up
                .setAutoCancel(true)                              // Auto-dismiss when tapped
                .build();

        // Show the notification using the system notification service
        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.notify(1, notification); // The '1' is the notification ID
    }
}
