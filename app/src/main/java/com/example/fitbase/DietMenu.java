package com.example.fitbase;
// Importing all the necessary libraries
import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.*;
import android.widget.ImageButton;

public class DietMenu extends AppCompatActivity {

    // Image buttons for each type of diet plan declared here
    private ImageButton keto, weight_loss, weight_gain, low_sodium, mediteranean, diabetic;

    @Override
    // onCreate method for the Diet Menu
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enables full screen layout support for newer Android devices
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_diet_menu);
        // Adjust padding based on system UI (like notch, nav bar etc.)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect the ImageButtons with the ones defined in XML layout
        keto = findViewById(R.id.keto1);
        weight_loss = findViewById(R.id.Weight_Loss);
        weight_gain = findViewById(R.id.Weight_Gain);
        low_sodium = findViewById(R.id.Low_Sodium);
        mediteranean = findViewById(R.id.Mediterranean);
        diabetic = findViewById(R.id.Diabetic);
        // Navigate to Keto Diet screen when Keto button is clicked
        keto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DietMenu.this, KetoDiet.class);
                startActivity(intent);
            }
        });
        // Navigate to Weight Loss Diet screen
        weight_loss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DietMenu.this, WeightLossDiet.class);
                startActivity(intent);
            }
        });
        // Navigate to Weight Gain Diet screen
        weight_gain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DietMenu.this, WeightGainDiet.class);
                startActivity(intent);
            }
        });
        // Navigate to Low Sodium Diet screen
        low_sodium.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DietMenu.this, LowSodiumDiet.class);
                startActivity(intent);
            }
        });
        // Navigate to Mediterranean Diet screen
        mediteranean.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DietMenu.this, MediterraneanDiet.class);
                startActivity(intent);
            }
        });
        // Navigate to Diabetic Diet screen
        diabetic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DietMenu.this, DiabeticDiet.class);
                startActivity(intent);
            }
        });
    }
}
