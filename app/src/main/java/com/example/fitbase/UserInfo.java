package com.example.fitbase;

// This class represents a User's profile information in the FitBase app.
public class UserInfo {
    // Unique ID for the user (usually auto-generated in database)
    private int id;

    // Full name of the user
    private String fullName;

    // User's password (in practice, this should be securely hashed)
    private String password;

    // Email address used for login and contact
    private String Email;

    // Age of the user
    private int Age;

    // Height of the user, in centimeters or meters depending on app logic
    private double Height;

    // Constructor to initialize all the user information
    public UserInfo(int id,String fullName, String password, String Email, int Age, double Height) {
        this.id = id;
        this.fullName = fullName;
        this.password = password;
        this.Email = Email;
        this.Age = Age;
        this.Height = Height;
    }

    // Getter and setter for User ID
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getter and setter for Full Name
    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Getter and setter for Password
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Getter and setter for Email
    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    // Getter and setter for Age
    public int getAge() {
        return Age;
    }

    public void setAge(int age) {
        Age = age;
    }

    // Getter and setter for Height
    public double getHeight() {
        return Height;
    }

    public void setHeight(double height) {
        Height = height;
    }
}
