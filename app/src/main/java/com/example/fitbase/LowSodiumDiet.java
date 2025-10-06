package com.example.fitbase;
// Import necessary libraries
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LowSodiumDiet extends AppCompatActivity {

    // Declare UI elements
    private ProgressBar progressBar;
    private CheckBox checkItem1, checkItem2, checkItem3;
    private Button resetButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_low_sodium_diet);

        // Initialize ProgressBar, Checkboxes, and Reset Button
        progressBar = findViewById(R.id.progressBar);
        checkItem1 = findViewById(R.id.checkItem1);
        checkItem2 = findViewById(R.id.checkItem2);
        checkItem3 = findViewById(R.id.checkItem3);
        resetButton = findViewById(R.id.resetButton);

        // Set up listeners to update progress
        checkItem1.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        checkItem2.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        checkItem3.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());

        // Reset Progress Button functionality
        resetButton.setOnClickListener(v -> resetProgress());
    }

    private void updateProgress() {
        int progress = 0;

        // Calculate the progress based on checked items
        if (checkItem1.isChecked()) progress++;
        if (checkItem2.isChecked()) progress++;
        if (checkItem3.isChecked()) progress++;

        // Update the progress bar
        progressBar.setProgress(progress);

        // Toast message when progress reaches 100%
        if (progress == 3) {
            Toast.makeText(this, "Congratulations! You've completed the checklist!", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetProgress() {
        // Reset all checkboxes and progress bar
        checkItem1.setChecked(false);
        checkItem2.setChecked(false);
        checkItem3.setChecked(false);
        progressBar.setProgress(0);

        Toast.makeText(this, "Checklist reset!", Toast.LENGTH_SHORT).show();
    }
}
