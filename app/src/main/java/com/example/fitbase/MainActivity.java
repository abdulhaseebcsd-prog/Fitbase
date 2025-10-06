package com.example.fitbase;
//Importing all the necessary libraries
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    //Declaring all the UI and UX elements
    private Button loginButton, signUpButton;
    private EditText Email_EditText, passwordEditText;
    private TextView textView;
    private ImageView imageView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // Linking UI components to variables from the xml file
        loginButton = findViewById(R.id.loginButton);
        signUpButton = findViewById(R.id.signUpButton);
        Email_EditText = findViewById(R.id.EmailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);

        //The signUp button will take you to the sign up page
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });
        //The login button will take you to the menu page after validation of the user credentials from the database
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Declaring the variables for the email and password for validation purposes
                String email_id = Email_EditText.getText().toString();
                String password = passwordEditText.getText().toString();
                //DataBase is used to validate the user credentials, So creating an object of it here to use it's methods
                DataBase_Link db = new DataBase_Link(MainActivity.this);
                //this IF statement checks if the email and password fields are empty or not
                if(email_id.isEmpty()||password.isEmpty()){
                    Toast.makeText(MainActivity.this, "Please fill all the fields", Toast.LENGTH_SHORT).show();
                }
                //this ELSE statement run the validation logic
                else{
                    //this IF calls the login checker method from the database class to check the credentials
                    if(db.LoginChecker(email_id,password)){
                        double height = db.getHeight(email_id);
                        String name = db.getName(email_id);
                        //if validated then it will take you to the menu page
                        Toast.makeText(MainActivity.this, "Login Successful, Welcome", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(MainActivity.this, MenuActivity.class);
                        intent.putExtra("Height", height);
                        intent.putExtra("Name", name);
                        startActivity(intent);
                    }
                    //if not validated then it will show a toast message
                    else{
                        Toast.makeText(MainActivity.this, "Login Failed", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}