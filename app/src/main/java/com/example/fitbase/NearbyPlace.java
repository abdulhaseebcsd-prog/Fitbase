package com.example.fitbase;

// Simple model class to represent a nearby place (e.g., gym or hospital)
public class NearbyPlace {
    private String name;
    private String address;

    // Constructor to initialize the place's name and address
    public NearbyPlace(String name, String address) {
        this.name = name;
        this.address = address;
    }

    // Getter method for the place's name
    public String getName() {
        return name;
    }

    // Getter method for the place's address
    public String getAddress() {
        return address;
    }
}
