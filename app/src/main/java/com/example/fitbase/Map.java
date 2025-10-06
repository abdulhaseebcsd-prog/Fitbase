package com.example.fitbase;
// Importing all the necessary libraries
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

// This activity handles showing a map and listing nearby hospitals and gyms using GoMaps API
public class Map extends AppCompatActivity implements OnMapReadyCallback {
    //Declaring all the map related variables
    private GoogleMap Mini_Map; // Google Map instance
    private FusedLocationProviderClient fusedLocationProviderClient; // Used to get the user’s current location
    private RecyclerView Hosiptals_RecyclerView, Gym_RecyclerView; // RecyclerViews to display hospitals and gyms
    private List<NearbyPlace> Hosiptals_List = new ArrayList<>();//to hold the data for the hospitals nearby
    private List<NearbyPlace> gym_List = new ArrayList<>();//to hold the data for the gyms nearby
    private NearbyPlaceAdapter hospitalAdapter, gymAdapter; // Adapters to link the data with the RecyclerViews

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map); // Load the layout for the map page

        // Link XML views to Java variables
        Hosiptals_RecyclerView = findViewById(R.id.nearbyHospitalsRecyclerView);
        Gym_RecyclerView = findViewById(R.id.nearbyGymsRecyclerView);
        Button Search_Button = findViewById(R.id.searchButton);

        // Set up adapters with empty lists after the API call to populate them
        hospitalAdapter = new NearbyPlaceAdapter(Hosiptals_List);
        gymAdapter = new NearbyPlaceAdapter(gym_List);

        // Use vertical layout for RecyclerViews for displaying purposes
        Hosiptals_RecyclerView.setLayoutManager(new LinearLayoutManager(this));
        Gym_RecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Attach adapters to their respective RecyclerViews
        Hosiptals_RecyclerView.setAdapter(hospitalAdapter);
        Gym_RecyclerView.setAdapter(gymAdapter);

        // Load map fragment and initialize the map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this); // Triggers onMapReady() once the map is loaded

        // Initialize fused location provider to get device’s last known location
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        // When user clicks the search button, fetch nearby hospitals and gyms
        Search_Button.setOnClickListener(v -> fetchNearbyPlaces());
    }

    // This method is triggered once the map is ready to use
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        Mini_Map = googleMap;
        enableUserLocation(); // Try enabling current location on the map
    }

    // Request location permissions if not already granted
    private void enableUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // User hasn't granted permission yet, ask for it
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        // Permission granted, now show user’s location on the map
        Mini_Map.setMyLocationEnabled(true);
    }

    // Get the user's last location and then call GoMaps API to find nearby places
    private void fetchNearbyPlaces() {
        // Again, make sure we have permission before trying to access location
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            return;

        // If we got permission, fetch the last known GPS location of the user
        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                // Using the same location, fetch both hospitals and gyms
                fetchPlaces(userLatLng, "hospital");
                fetchPlaces(userLatLng, "gym");
            }
        });
    }

    // This method talks to the GoMaps API to get places like hospitals or gyms around given coordinates
    private void fetchPlaces(LatLng location, String type) {
        String apiKey = "AlzaSymiP_yHf9tNZOE5BtdDa5KafxPsSaCuXnz"; // Your GoMaps API key Here
        String url = "https://maps.gomaps.pro/maps/api/place/nearbysearch/json?" +
                "location=" + location.latitude + "," + location.longitude +
                "&radius=2000" + // Looking for places within 2km radius
                "&type=" + type +
                "&key=" + apiKey;

        // For debugging: print the URL being requested
        Log.d("FitBaseMap", "Requesting: " + url);
        Log.d("FitBaseMap", "User Location: " + location.latitude + ", " + location.longitude);

        // Network operations should not run on the main thread – using a background thread
        new Thread(() -> {
            try {
                // Open the connection to GoMaps API
                URL urlObj = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();
                conn.connect(); // Initiate connection

                // Read the response data
                InputStream inputStream = conn.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder builder = new StringBuilder();
                String line;

                // Reading response line by line
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }

                // Print the full response for debugging purposes
                Log.d("FitBaseMap", "Response: " + builder.toString());

                // Parse JSON data received from API
                JSONObject response = new JSONObject(builder.toString());
                JSONArray results = response.getJSONArray("results"); // "results" contains the array of places

                List<NearbyPlace> places = new ArrayList<>();
                for (int i = 0; i < results.length(); i++) {
                    JSONObject obj = results.getJSONObject(i);
                    String name = obj.getString("name"); // Name of the place
                    String address = obj.optString("vicinity", "No address available"); // Nearby address (if available)
                    places.add(new NearbyPlace(name, address)); // Add this place to our list
                }

                // Now that we have our data, update the UI (must be done on main thread)
                runOnUiThread(() -> {
                    if (type.equals("hospital")) {
                        Hosiptals_List.clear(); // Clear previous results
                        Hosiptals_List.addAll(places); // Add new ones
                        hospitalAdapter.notifyDataSetChanged(); // Refresh the RecyclerView
                    } else {
                        gym_List.clear(); // Same as above but for gyms
                        gym_List.addAll(places);
                        gymAdapter.notifyDataSetChanged();
                    }
                });

            } catch (Exception e) {
                // Something went wrong (bad response, network issue, etc.)
                Log.e("FitBaseMap", "Error fetching places: ", e);
            }
        }).start(); // Don’t forget to actually start the thread
    }
}
