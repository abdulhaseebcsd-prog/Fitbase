package com.example.fitbase;
//All the necessary import statements are imported here
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import android.view.View;
import android.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BMI_Calculator extends AppCompatActivity {
    //declaring all the UI/UX elements
    private Button Calculate_button,Suggested_Diet_Button;
    private EditText Height_input_EditText,Weight_input_EditText;
    private TextView Answer_text,Suggested_Diet_TextView;
    private Double weight,height, BMI;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bmi_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //declared fields are initialized here.....
        Calculate_button = findViewById(R.id.CalculateButton);
        Height_input_EditText = findViewById(R.id.HeightEditText);
        Weight_input_EditText = findViewById(R.id.WeightText);
        Answer_text = findViewById(R.id.ANStextView);
        Suggested_Diet_Button = findViewById(R.id.btn_SD);
        Suggested_Diet_TextView = findViewById(R.id.tv_SD);
        Intent i = getIntent();
        height = i.getDoubleExtra("Height", 0);
        Height_input_EditText.setText(height.toString());
        Calculate_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String Users_height_input = Height_input_EditText.getText().toString();
                String weightInput = Weight_input_EditText.getText().toString();
                //checking if the input is empty
                if (TextUtils.isEmpty(Users_height_input) || TextUtils.isEmpty(weightInput)) {
                    //displaying this message to the user if the input is empty
                    Toast.makeText(BMI_Calculator.this, "Please enter both height and weight", Toast.LENGTH_SHORT).show();
                }
                //Using a try-catch for catch any exception that may occur
                else {
                    try {
                        height = Double.parseDouble(Users_height_input);
                        weight = Double.parseDouble(weightInput);
                        //checking if the input is valid
                        if (height>= 250 || weight>=200|| height<=0 || weight<=0) {
                            //displaying this message to the user if the input is invalid
                            Toast.makeText(BMI_Calculator.this, "Invalid input. Please enter valid numbers.", Toast.LENGTH_SHORT).show();
                        } else {
                            // Converting the height into meters for further calculations
                            double Height_in_meters = height / 100;
                            // Calculates the body mass index for the user
                            BMI = weight / (Height_in_meters * Height_in_meters);
                            String category;
                            //After the BMI is calculated it is sent through these if statements to check in which category the user comes in.....
                            if (BMI < 18.5) {
                                category = "Underweight";
                                Suggested_Diet_TextView.setText("Check out Weight Gain Diet Plan");
                                Suggested_Diet_Button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent intent = new Intent(BMI_Calculator.this, WeightGainDiet.class);
                                        startActivity(intent);
                                    }
                                });
                            }
                            // Checking the BMI category for the user to suggest a diet plan later on and displaying it back to the user....
                            else if (BMI >= 18.5 && BMI < 24.9) {
                                category = "Normal weight";
                                Suggested_Diet_TextView.setText("Check out Keto Diet Plan to maintain weight");
                                Suggested_Diet_Button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent intent = new Intent(BMI_Calculator.this, KetoDiet.class);
                                        startActivity(intent);
                                    }
                                });
                            }
                            //check weather the user comes under the overweight category or not
                            else if (BMI >= 25 && BMI < 29.9) {
                                category = "Overweight";
                                Suggested_Diet_TextView.setText("Check out Weight Loss Diet Plan");
                                Suggested_Diet_Button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent intent = new Intent(BMI_Calculator.this, WeightLossDiet.class);
                                        startActivity(intent);
                                    }
                                });
                            }
                            //after all the option are false the users BMI is declared Obese
                            else {
                                category = "Obesity";
                                Suggested_Diet_TextView.setText("Check out Weight Loss Diet Plan");
                                Suggested_Diet_Button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent intent = new Intent(BMI_Calculator.this, WeightLossDiet.class);
                                        startActivity(intent);
                                    }
                                });
                            }
                            // Displaying the BMI to the user on the text View
                            String formattedBMI = String.format("%.2f", BMI);
                            Answer_text.setText("Your BMI is "+formattedBMI+" and you are "+category);
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(BMI_Calculator.this, "Invalid input. Please enter valid numbers.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

    }
}
