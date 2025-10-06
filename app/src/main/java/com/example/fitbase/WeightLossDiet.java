package com.example.fitbase;
//Importing the necessary libraries
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WeightLossDiet extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        //this method calls the onCreate method of the parent class
        super.onCreate(savedInstanceState);
        //this method intents to make the app edge to edge
        EdgeToEdge.enable(this);
        //this method sets the layout for the activity
        setContentView(R.layout.activity_weight_loss_diet);
        //this method sets the padding for the activity
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}