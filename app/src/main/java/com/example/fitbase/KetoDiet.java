package com.example.fitbase;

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

public class KetoDiet extends AppCompatActivity {

    // Progress bar to show checklist completion
    private ProgressBar progress_bar;

    // Checkboxes for diet checklist items
    private CheckBox check_healthy_fats, check_vegetables, check_proteins,
            check_dairy, check_nuts, check_hydration;

    // Button to reset checklist
    private Button reset_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable full-screen edge-to-edge layout
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_keto_diet);

        // Apply padding for system bars (status, nav)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets system_bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(system_bars.left, system_bars.top, system_bars.right, system_bars.bottom);
            return insets;
        });

        // Initialize UI/UX Elements
        progress_bar = findViewById(R.id.progressBar);
        check_healthy_fats = findViewById(R.id.checkHealthyFats);
        check_vegetables = findViewById(R.id.checkVegetables);
        check_proteins = findViewById(R.id.checkProteins);
        check_dairy = findViewById(R.id.checkDairy);
        check_nuts = findViewById(R.id.checkNuts);
        check_hydration = findViewById(R.id.checkHydration);
        reset_button = findViewById(R.id.resetButton);

        // Set listeners to update progress when any checkbox state changes
        check_healthy_fats.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        check_vegetables.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        check_proteins.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        check_dairy.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        check_nuts.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());
        check_hydration.setOnCheckedChangeListener((buttonView, isChecked) -> updateProgress());

        // Reset the checklist and progress bar on button click
        reset_button.setOnClickListener(v -> resetProgress());
    }

    // Calculate how many items are checked and update the progress bar
    private void updateProgress() {
        int progress = 0;

        if (check_healthy_fats.isChecked()) progress++;
        if (check_vegetables.isChecked()) progress++;
        if (check_proteins.isChecked()) progress++;
        if (check_dairy.isChecked()) progress++;
        if (check_nuts.isChecked()) progress++;
        if (check_hydration.isChecked()) progress++;

        progress_bar.setProgress(progress, true);

        if (progress == 6) {
            Toast.makeText(this, "Congratulations! You've completed the checklist!", Toast.LENGTH_SHORT).show();
        }
    }

    // Reset all checkboxes and progress bar
    private void resetProgress() {
        check_healthy_fats.setChecked(false);
        check_vegetables.setChecked(false);
        check_proteins.setChecked(false);
        check_dairy.setChecked(false);
        check_nuts.setChecked(false);
        check_hydration.setChecked(false);
        progress_bar.setProgress(0);

        Toast.makeText(this, "Checklist reset!", Toast.LENGTH_SHORT).show();
    }
}
