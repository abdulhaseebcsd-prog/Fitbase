package com.example.fitbase;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

public class MenuActivity extends AppCompatActivity {
    // UI components for different features
    private ImageButton bmi, diet, steps, calories, medicationReminder, waterReminder, aiAssistant, mapTracker;
    private TextView textView;
    private ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge display
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);

        // Handle padding for system UI elements (e.g., status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Link UI components with their respective views in the layout
        bmi = findViewById(R.id.bmibtn);
        diet = findViewById(R.id.deitplanbtn);
        steps = findViewById(R.id.steps);
        calories = findViewById(R.id.calories);
        medicationReminder = findViewById(R.id.Medsbtn);
        waterReminder = findViewById(R.id.Waterbtn);
        aiAssistant = findViewById(R.id.AI);
        mapTracker = findViewById(R.id.Map);

        // Retrieve user data passed from previous activity
        Intent i = getIntent();
        String name = i.getStringExtra("Name");
        Double Height = i.getDoubleExtra("Height", 0);

        // Set personalized welcome message
        textView = findViewById(R.id.Subhd);
        textView.setText("Welcome, " + name);

        // Navigate to BMI Calculator and pass height value
        bmi.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, BMI_Calculator.class);
            intent.putExtra("Height", Height);
            startActivity(intent);
        });

        // Navigate to Diet Menu screen
        diet.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, DietMenu.class)));

        // Navigate to Step Counter screen
        steps.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, StepCounter.class)));

        // Navigate to Calorie Tracker screen
        calories.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, Calories.class)));

        // Navigate to Medication Reminder screen
        medicationReminder.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, Med_Reminder.class)));

        // Navigate to Water Intake Reminder screen
        waterReminder.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, Water_Reminder.class)));

        // Navigate to AI Assistant chat screen
        aiAssistant.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, Ai_chatbot.class)));

        // Navigate to Map Tracker screen (e.g., nearby gyms/hospitals)
        mapTracker.setOnClickListener(v -> startActivity(new Intent(MenuActivity.this, Map.class)));
    }
}
