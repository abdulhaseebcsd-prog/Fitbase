package com.example.fitbase;
//Importing all the necessary libraries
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

public class DiabeticDiet extends AppCompatActivity {
    //Declaring all the UI and UX elements 
    private ProgressBar Progress_Bar;
    private CheckBox Fats_checkBox, Vegies_checkBox, Proteins_checkBox, Grains_checkBox, Hydration_checkBox, Portion_checkBox;
    private Button Reset_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // For edge-to-edge UI support on newer devices
        setContentView(R.layout.activity_diabetic_diet);

        // Handles padding for system bars (like notch, nav bar etc.)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Linking UI components to variables (must match IDs in XML layout)
        Progress_Bar = findViewById(R.id.progressBar);
        Vegies_checkBox = findViewById(R.id.checkVegetables);
        Proteins_checkBox = findViewById(R.id.checkProteins);
        Grains_checkBox = findViewById(R.id.checkWholeGrains);
        Fats_checkBox = findViewById(R.id.checkHealthyFats);
        Hydration_checkBox = findViewById(R.id.checkHydration);
        Portion_checkBox = findViewById(R.id.checkPortionControl);
        Reset_button = findViewById(R.id.resetButton);

        // Every checkbox will trigger progress update when toggled
        Vegies_checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> ProgressUpdate());
        Proteins_checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> ProgressUpdate());
        Grains_checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> ProgressUpdate());
        Fats_checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> ProgressUpdate());
        Hydration_checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> ProgressUpdate());
        Portion_checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> ProgressUpdate());

        // Reset everything when reset button is clicked
        Reset_button.setOnClickListener(v -> ProgressReset());
    }

    // Method to update progress based on checked boxes
    private void ProgressUpdate() {
        int progress = 0;

        // Increase progress for each selected healthy habit
        if (Vegies_checkBox.isChecked()){ progress++;}
        if (Proteins_checkBox.isChecked()) {progress++;}
        if (Grains_checkBox.isChecked()) {progress++;}
        if (Fats_checkBox.isChecked()){ progress++;}
        if (Hydration_checkBox.isChecked()) {progress++;}
        if (Portion_checkBox.isChecked()) {progress++;}

        // Reflect updated progress on the progress bar
        Progress_Bar.setProgress(progress);

        // If all boxes are checked, show a congratulatory message
        if (progress == 6) {
            Toast.makeText(this, "Congratulations! You've completed the checklist!", Toast.LENGTH_SHORT).show();
        }
    }

    // Method to reset all checkboxes and progress bar
    private void ProgressReset() {
        // Uncheck every item
        Vegies_checkBox.setChecked(false);
        Proteins_checkBox.setChecked(false);
        Grains_checkBox.setChecked(false);
        Fats_checkBox.setChecked(false);
        Hydration_checkBox.setChecked(false);
        Portion_checkBox.setChecked(false);
        // Reset progress bar to zero
        Progress_Bar.setProgress(0);
        // Let the user know the checklist was reset
        Toast.makeText(this, "Checklist reset!", Toast.LENGTH_SHORT).show();
    }
}
