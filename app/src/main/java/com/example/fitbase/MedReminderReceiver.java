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

public class MedReminderReceiver extends BroadcastReceiver {

    // Notification channel ID for Android O and above
    private static final String CHANNEL_ID = "med_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Retrieve the medication name from the intent extras
        String medName = intent.getStringExtra("medName");

        // Set the default notification sound
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        // Create a notification channel if running on Android O (API 26) or higher
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Medication Reminder", // User-visible channel name
                    NotificationManager.IMPORTANCE_HIGH // High importance for immediate alert
            );
            // Get the system notification manager
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                // Register the channel with the system
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Build the actual notification to show to the user
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_med_reminder) // App icon to show in the notification
                .setContentTitle("Medication Reminder") // Notification title
                .setContentText("Time to take: " + medName) // Message body with dynamic med name
                .setSound(soundUri) // Set the alert sound
                .setPriority(NotificationCompat.PRIORITY_HIGH) // Ensure high-priority delivery
                .setAutoCancel(true) // Dismiss notification when tapped
                .build();

        // Show the notification using NotificationManager
        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            // Display the notification with an ID (can be used to update/cancel later)
            notificationManager.notify(2, notification);
        }
    }
}
