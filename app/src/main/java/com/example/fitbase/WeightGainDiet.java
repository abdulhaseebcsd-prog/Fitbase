package com.example.fitbase;
//Importing all the necessary libraries
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class WeightGainDiet extends AppCompatActivity {

    // UI/UX elements are declared here
    private Spinner GainRate_dropdown, ActivityLevel_dropdown;
    private TextView User_result;
    private EditText EditText_Age, EditText_Weight;
    private Button Calculate_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weight_gain_diet);

        //this method intents to make the app edge to edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Linking all our UI components with the layout
        GainRate_dropdown = findViewById(R.id.spinner_gain_rate);
        ActivityLevel_dropdown = findViewById(R.id.spinner_activity_level);
        User_result = findViewById(R.id.tv_result);
        EditText_Age = findViewById(R.id.et_age);
        EditText_Weight = findViewById(R.id.et_weight);
        Calculate_button = findViewById(R.id.btn_calculate);

        // Loaded the values into the dropdowns (spinners) from strings.xml file
        Spinner_populate(GainRate_dropdown, R.array.gain_rate_array);
        Spinner_populate(ActivityLevel_dropdown, R.array.activity_level_array);

        // A button method to make sure an event is performed when the button is clicked
        Calculate_button.setOnClickListener(v -> Calculate_Calorie());
    }

    // Created a method that Populates the dropdown menus with options from a string array in strings.xml
    private void Spinner_populate(Spinner spinner, int arrayResource) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayResource, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    // Main logic for the calculation of the calories
    private void Calculate_Calorie() {
        // Grab values from the input fields from the user
        String User_age = EditText_Age.getText().toString().trim();
        String User_Weight = EditText_Weight.getText().toString().trim();

        // this IF Statement Checks if inputs are empty or not, if it is then display a toast message
        if (User_age.isEmpty() || User_Weight.isEmpty()) {
            Toast.makeText(this, "Please enter both age and weight", Toast.LENGTH_SHORT).show();
            return;
        }
        int age;
        double weight;

        // Try converting the text to numbers, mostly using for error handling by using a try catch block
        try {
            age = Integer.parseInt(User_age);
            weight = Double.parseDouble(User_Weight);
        }
        //this catches any number format exceptions and displays a toast message
        catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input. Use numbers only.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Checking if the age is within a realistic range. If not, display a toast message
        if (age < 10 || age > 120) {
            Toast.makeText(this, "Please enter age between 10 and 120", Toast.LENGTH_SHORT).show();
            return;
        }

        // checking if the weight is within a Realistic range. If not, display a toast message
        if (weight < 30 || weight > 300) {
            Toast.makeText(this, "Please enter weight between 30 and 300 kg", Toast.LENGTH_SHORT).show();
            return;
        }

        // Since we are using the Approximate formula of  Mifflin-St Jeor Equations, we are also going to use the approximate height to Calculate BMR
        double height = 170;//Average Height
        double bmr = BMR_Calculate(weight, height, age);//Calculating the BMR

        // Get user's selected activity level and weight gain goal
        double User_Activity = Activity_Value(ActivityLevel_dropdown.getSelectedItem().toString());
        double User_Calorie = Calorie_Value(GainRate_dropdown.getSelectedItem().toString());

        // Final calorie calculation (basic formula: BMR * activity + surplus)
        double Total_Calories = (bmr * User_Activity) + User_Calorie;

        // Display result
        User_result.setText(String.format("Your daily calorie intake should be: %.0f kcal", Total_Calories));
    }

    // Calculates BMR using Mifflin-St Jeor equation (currently male version)
    private double BMR_Calculate(double weight, double height, int age) {
        return (10 * weight) + (6.25 * height) - (5 * age) + 5;
    }

    // Based on the User's choice it returns the value of the activity level
    private double Activity_Value(String activityLevel) {
        switch (activityLevel) {
            case "Lightly Active (1-3 days/week)":
                return 1.375;
            case "Moderately Active (3-5 days/week)":
                return 1.55;
            case "Very Active (6-7 days/week)":
                return 1.725;
            case "Super Active (Athlete level)":
                return 1.9;
            default:
                return 1.2; // sedentary
        }
    }

    // Based on the User's choice it returns the value of the weight gain goal
    private double Calorie_Value(String gainRate) {
        switch (gainRate) {
            case "Slow (0.25 kg/week)":
                return 250;
            case "Moderate (0.5 kg/week)":
                return 500;
            case "Fast (1 kg/week)":
                return 1000;
            default:
                return 0;
        }
    }
}
