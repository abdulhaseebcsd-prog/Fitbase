package com.example.fitbase;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SignUpActivity extends AppCompatActivity {

    // UI components for input and buttons
    private EditText Name, Email, Age, Height, Password, ConfPassword;
    private Button Signup_Button, Back_Button;
    private TextView signUpTitle;

    // Database helper instance
    DataBase_Link db = new DataBase_Link(SignUpActivity.this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Enables drawing behind system bars (modern UI feature)
        EdgeToEdge.enable(this);

        // Linking UI elements to Java variables
        Name = findViewById(R.id.editTextFullName);
        Email = findViewById(R.id.editTextEmail);
        Age = findViewById(R.id.editTextAge);
        Height = findViewById(R.id.editTextHeight);
        Password = findViewById(R.id.editTextPassword);
        ConfPassword = findViewById(R.id.editTextConfirmPassword);
        Signup_Button = findViewById(R.id.btnSignUp);
        Back_Button = findViewById(R.id.btnBackToLogin);
        signUpTitle = findViewById(R.id.signUpTitle);

        // Back button returns user to login screen
        Back_Button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        // Sign-up button logic
        Signup_Button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get user input from the fields
                String name = Name.getText().toString();
                String email = Email.getText().toString();
                String age = Age.getText().toString();
                String height = Height.getText().toString();
                String password = Password.getText().toString();
                String confPassword = ConfPassword.getText().toString();

                // Check if any field is empty
                if (name.isEmpty() || email.isEmpty() || age.isEmpty() || height.isEmpty() || password.isEmpty() || confPassword.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "All fields are required to be filled", Toast.LENGTH_SHORT).show();
                } else {
                    // Validate email format
                    if (!isValidEmail(email)) {
                        Toast.makeText(SignUpActivity.this, "Please enter a valid Email", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Check if passwords match
                    if (!checkPass(password, confPassword)) {
                        Toast.makeText(SignUpActivity.this, "Passwords do not match, Please Re-enter the Passwords", Toast.LENGTH_SHORT).show();
                        return;
                    } else {
                        // Check if email is already registered
                        if (db.EmailChecker(email)) {
                            Toast.makeText(SignUpActivity.this, "Email already exists, Please choose a different Email", Toast.LENGTH_SHORT).show();
                        } else {
                            // Parse numeric values
                            int USER_AGE = Integer.parseInt(age);
                            double User_Height = Double.parseDouble(height);

                            // Create a new user object and store it in the database
                            UserInfo user = new UserInfo(0, name, password, email, USER_AGE, User_Height);
                            db.addUser(user);

                            // Navigate to the login screen and show success message
                            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                            startActivity(intent);
                            Toast.makeText(SignUpActivity.this, "Horray, Sign Up Successful", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
        });
    }

    // Helper method to compare password and confirm password
    public boolean checkPass(String pass, String confPass) {
        return pass.equals(confPass);
    }

    // Email validation logic: checks for proper structure and character placement
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }

        boolean hasAtSymbol = false;
        boolean hasDotAfterAt = false;
        boolean hasValidChars = true;

        for (int i = 0; i < email.length(); i++) {
            char ch = email.charAt(i);

            // No spaces allowed
            if (ch == ' ') {
                hasValidChars = false;
                break;
            }

            // '@' must appear only once and not at start/end
            if (ch == '@') {
                if (hasAtSymbol || i == 0 || i == email.length() - 1) {
                    return false;
                }
                hasAtSymbol = true;
            }

            // '.' must come after '@', not directly after '@' or at end/start
            if (ch == '.') {
                if (i == 0 || i == email.length() - 1 || email.charAt(i - 1) == '@' || email.charAt(i - 1) == '.') {
                    return false;
                }
                if (hasAtSymbol) {
                    hasDotAfterAt = true;
                }
            }
        }

        // Return true only if all checks pass
        return hasAtSymbol && hasDotAfterAt && hasValidChars;
    }
}
