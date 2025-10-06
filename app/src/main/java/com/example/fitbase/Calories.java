package com.example.fitbase;
//Importing all the necessary libraries
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Calories extends AppCompatActivity {
    //declaring all the UI/UX elements
    private ProgressBar backgroundProgressBar, progressBar;
    private TextView caloriesBurned;
    private Button resetButton;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calories);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //initializing all the UI/UX elements
        DataBase_Link db = new DataBase_Link(this);
        backgroundProgressBar = findViewById(R.id.backgroundProgressBar);
        progressBar = findViewById(R.id.progressBar);
        caloriesBurned = findViewById(R.id.caloriesBurned);
        resetButton = findViewById(R.id.resetButton);
        //getting the steps from the database and calculating the calories burned
        int steps = db.getStepsWalked();
        int maxSteps = 100000;
        float calories = steps * 0.04f;
        updateUI(steps, calories, maxSteps);
        //resetting the progress bar
        resetButton.setOnClickListener(v -> {
            resetProgress();
        });
    }
    //updating the progress bar and calories burned
    private void updateUI(int steps, float calories, int maxSteps) {
        int progress = (int) ((steps / (float) maxSteps) * 100);
        progressBar.setProgress(progress);
        backgroundProgressBar.setProgress(progress);
        caloriesBurned.setText("Calories Burned: " + String.format("%.2f", calories) + " kcal");
    }

    //resetting the progress bar
    private void resetProgress() {
        progressBar.setProgress(0);
        backgroundProgressBar.setProgress(0);
        caloriesBurned.setText("Calories Burned: 0 kcal");
    }
}
