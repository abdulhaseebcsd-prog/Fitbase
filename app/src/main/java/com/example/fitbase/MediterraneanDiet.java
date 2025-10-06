package com.example.fitbase;
// Importing all the necessary libraries
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MediterraneanDiet extends AppCompatActivity {

    //Declaring all the UI/UX components
    private ProgressBar Progress_Bar;
    private CheckBox CheckBox1, CheckBox2, CheckBox3;
    private Button Reset_Button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Makes layout edge-to-edge on supported devices
        setContentView(R.layout.activity_mediterranean_diet);

        // Handling system UI insets like status bar, navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // initialise UI elements to variables to their xml layouts
        Progress_Bar = findViewById(R.id.progressBar);
        CheckBox1 = findViewById(R.id.Fats_Checkbox);
        CheckBox2 = findViewById(R.id.Vegies_Checkbox);
        CheckBox3 = findViewById(R.id.Seafood_Checkbox);
        Reset_Button = findViewById(R.id.resetButton);

        // When a checkbox is toggled, it updates the progress of the list
        CheckBox1.setOnCheckedChangeListener((buttonView, isChecked) -> Progress_update());
        CheckBox2.setOnCheckedChangeListener((buttonView, isChecked) -> Progress_update());
        CheckBox3.setOnCheckedChangeListener((buttonView, isChecked) -> Progress_update());

        // Reset progress and uncheck all boxes after clicking on this button
        Reset_Button.setOnClickListener(v -> resetProgress());
    }

    // Method to update the progress bar based on how many items are checked
    public void Progress_update() {
        int progress = 0;
        // Count how many checkboxes are checked
        if (CheckBox1.isChecked()) progress++;
        if (CheckBox2.isChecked()) progress++;
        if (CheckBox3.isChecked()) progress++;
        // Set the progress bar value accordingly
        Progress_Bar.setProgress(progress);

        // Show appropriate message when all items are checked
        if (progress == 3) {
            Toast.makeText(this, "Congratulations! You've completed the checklist!", Toast.LENGTH_SHORT).show();
        }
    }

    // Reset all checkboxes and the progress bar
    private void resetProgress() {
        CheckBox1.setChecked(false);
        CheckBox2.setChecked(false);
        CheckBox3.setChecked(false);
        Progress_Bar.setProgress(0); // Reset progress to 0
    }
}
