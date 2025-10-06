package com.example.fitbase;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Water_Reminder extends AppCompatActivity {

    // UI components
    EditText waterIntervalInput;
    Switch waterSwitch;
    Button saveBtn, resetBtn;

    // Database helper and alarm setup
    DataBase_Link dbHelper;
    AlarmManager alarmManager;
    PendingIntent pendingIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enables modern edge-to-edge layout support
        EdgeToEdge.enable(this);

        // Set the layout for this activity
        setContentView(R.layout.activity_water_reminder);

        // Adjust UI to fit under system bars (like status bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect layout elements with their XML counterparts
        dbHelper = new DataBase_Link(this);
        waterIntervalInput = findViewById(R.id.waterIntervalInput);
        waterSwitch = findViewById(R.id.waterSwitch);
        saveBtn = findViewById(R.id.saveWaterRemindersBtn);
        resetBtn = findViewById(R.id.resetWaterRemindersBtn);

        // Load saved values (if any) from the database
        int savedInterval = dbHelper.getWaterInterval();
        boolean isReminderOn = dbHelper.isWaterReminderEnabled();

        // Pre-fill the interval input and switch based on saved data
        if (savedInterval > 0)
            waterIntervalInput.setText(String.valueOf(savedInterval));
        waterSwitch.setChecked(isReminderOn);

        // Handle Save Button click
        saveBtn.setOnClickListener(v -> {
            String intervalStr = waterIntervalInput.getText().toString().trim();

            if (!intervalStr.isEmpty()) {
                int intervalHours = Integer.parseInt(intervalStr);

                if (waterSwitch.isChecked()) {
                    // If switch is ON, set the reminder using AlarmManager
                    setReminder(intervalHours);
                    dbHelper.saveWaterReminder(intervalHours, true);
                    Toast.makeText(this, "Reminder set!", Toast.LENGTH_SHORT).show();
                } else {
                    // If switch is OFF, cancel any existing reminder
                    cancelReminder();
                    dbHelper.saveWaterReminder(0, false);
                    Toast.makeText(this, "Reminder disabled!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // If user didn't enter interval
                Toast.makeText(this, "Please enter interval", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle Reset Button click
        resetBtn.setOnClickListener(v -> {
            // Cancel reminder and clear input
            cancelReminder();
            waterIntervalInput.setText("");
            waterSwitch.setChecked(false);
            dbHelper.saveWaterReminder(0, false);
            Toast.makeText(this, "Reminder reset", Toast.LENGTH_SHORT).show();
        });

    }

    // Method to schedule the alarm for water reminders
    private void setReminder(int intervalHours) {
        Intent intent = new Intent(this, WaterReminderReceiver.class);
        pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        // Convert interval to milliseconds (here it's every few *minutes* for demo; normally hours)
        long intervalMillis = intervalHours * 60 * 1000L;

        // First alarm starts after the interval
        long startTime = System.currentTimeMillis() + intervalMillis;

        // Set a repeating alarm
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, startTime, intervalMillis, pendingIntent);
    }

    // Method to cancel any active reminder
    private void cancelReminder() {
        Intent intent = new Intent(this, WaterReminderReceiver.class);
        pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager == null)
            alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        alarmManager.cancel(pendingIntent);  // Cancel the alarm
    }

}
