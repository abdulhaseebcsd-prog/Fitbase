package com.example.fitbase;
// Importing all the necessary libraries
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowInsetsCompat;
import androidx.activity.EdgeToEdge;

public class Med_Reminder extends AppCompatActivity {

    // UI components for input and controls
    private EditText Med_interval, Med_Name;
    private Switch Med_Switch;
    private Button Save_button, Reset_button;
    private DataBase_Link dbLink;

    // Unique request code for medication reminder PendingIntent
    private static final int MED_REQUEST_CODE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Makes UI edge-to-edge for better immersion
        setContentView(R.layout.activity_med_reminder);

        // Handle padding for system UI (status/nav bars)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind UI elements to variables
        Med_interval = findViewById(R.id.medIntervalInput);
        Med_Name = findViewById(R.id.medNameInput);
        Med_Switch = findViewById(R.id.medSwitch);
        Save_button = findViewById(R.id.saveMedRemindersBtn);
        Reset_button = findViewById(R.id.resetMedRemindersBtn);
        dbLink = new DataBase_Link(this); // Initialize DB helper after creating a object of it

        loadSavedValues(); // Load saved reminder values if any

        // Handle Save button click
        Save_button.setOnClickListener(v -> {
            String intervalStr = Med_interval.getText().toString().trim();
            String name = Med_Name.getText().toString().trim();
            boolean isEnabled = Med_Switch.isChecked();

            // Validation: make sure inputs are not empty
            if (intervalStr.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int intervalMIns = Integer.parseInt(intervalStr);
            dbLink.saveMedicationReminder(intervalMIns, name, isEnabled); // Save to DB

            // Set or cancel alarm based on switch
            if (isEnabled) {
                setReminder(intervalMIns);
                Toast.makeText(this, "Medication Reminder Set", Toast.LENGTH_SHORT).show();
            }
            // If switch is off, cancel reminder
            else {
                cancelReminder();
                Toast.makeText(this, "Reminder Disabled", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle Reset button click
        Reset_button.setOnClickListener(v -> {
            Med_interval.setText(""); // Clear input field
            Med_Name.setText("");     // Clear input field
            Med_Switch.setChecked(false);  // Turn off the switch
            cancelReminder();             // Cancel any active reminders
            dbLink.saveMedicationReminder(0, "", false); // Reset DB values
            Toast.makeText(this, "Reminder Reset", Toast.LENGTH_SHORT).show();
        });
    }

    // Schedule repeating alarm using AlarmManager
    private void setReminder(int intervalMIns) {
        long intervalMillis = intervalMIns * 60L * 1000L; // Convert minutes to milliseconds
        String medName = Med_Name.getText().toString().trim();
        Intent intent = new Intent(this, MedReminderReceiver.class);
        intent.putExtra("medName", medName); // Pass med name to broadcast
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, MED_REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        long startTime = System.currentTimeMillis() + intervalMillis; // Start after given delay
        alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, startTime, intervalMillis, pendingIntent); // Set the repeating alarm
    }

    // Cancel existing alarm
    private void cancelReminder() {
        Intent intent = new Intent(this, MedReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, MED_REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(pendingIntent); // Stop the repeating alarm
    }

    // Load previously saved reminder values from DB
    private void loadSavedValues() {
        int savedInterval = dbLink.getMedicationInterval();
        String savedName = dbLink.getMedicationName();
        boolean isEnabled = dbLink.isMedicationReminderEnabled();

        // Only populate if a valid interval is saved
        if (savedInterval > 0) {
            Med_interval.setText(String.valueOf(savedInterval));
        }
        Med_Name.setText(savedName);
        Med_Switch.setChecked(isEnabled); // Restore switch state
    }
}
