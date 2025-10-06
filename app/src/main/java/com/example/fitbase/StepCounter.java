package com.example.fitbase;

import android.content.Context;
import android.database.*;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import java.util.Locale;


public class StepCounter extends AppCompatActivity implements SensorEventListener {
    //Declaring Variables for UI elements and sensors
    private SensorManager sensorManager;
    private Sensor stepSensor;
    private TextView textViewSteps, textViewDistance, textViewTime, stepsGoalTextView;
    private ProgressBar progressBar;
    private EditText editTextGoal;
    private Button buttonPause;
    private int stepCount = 0;
    private long timepaused = 0;
    private boolean ispaused = false;
    private float stepLengthInmeters = 0.762f; // average step length in meters
    private long startTime = 0;
    private int stepCountTarget = 5000; // default goal

    private DataBase_Link dbLink;

    // Handler for updating the timer every second
    private Handler timeHandler = new Handler();
    private Runnable timeRunnable = new Runnable() {
        @Override
        public void run() {
            long miliseconds = System.currentTimeMillis() - startTime;
            int seconds = (int) (miliseconds / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            textViewTime.setText(String.format(Locale.getDefault(),"Time: %02d:%02d", minutes, seconds));
            timeHandler.postDelayed(this,1000); // updates every second
        }

    };

    @Override
    protected void onStop() {
        super.onStop();
        // stop sensor and timer to save battery when activity is not visible
        if(stepSensor!=null){
            sensorManager.unregisterListener(this);
            timeHandler.removeCallbacks(timeRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        // re-register sensor and resume timer
        if(stepSensor!=null){
            sensorManager.registerListener(this,stepSensor,SensorManager.SENSOR_DELAY_NORMAL);
            timeHandler.postDelayed(timeRunnable,0);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_step_counter);

        // Initialize the database link to get stored step goal and data
        dbLink = new DataBase_Link(this);

        // Initialize UI elements
        textViewSteps = findViewById(R.id.textView_steps);
        textViewDistance = findViewById(R.id.textView_distance);
        textViewTime = findViewById(R.id.textView_time);
        progressBar = findViewById(R.id.progressBar);
        editTextGoal = findViewById(R.id.editText_goal);
        stepsGoalTextView = findViewById(R.id.Targeted_Step_textView);
        Button buttonSetGoal = findViewById(R.id.button_setGoal);
        Button buttonReset = findViewById(R.id.button_Reset);
        buttonPause = findViewById(R.id.Pause);

        startTime=System.currentTimeMillis(); // track starting time for timer

        sensorManager=(SensorManager)getSystemService(Context.SENSOR_SERVICE);
        stepSensor=sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);

        // Load previous data from DB
        progressBar.setMax(stepCountTarget);
        stepCount = dbLink.getStepsWalked();
        textViewSteps.setText("Steps: " + stepCount);
        float distance = dbLink.getDistance();
        textViewDistance.setText("Distance: " + String.format("%.2f", distance) + " km");

        // Update progress bar based on saved progress
        int progress = (int) ((stepCount / (float) stepCountTarget) * 100);
        progressBar.setProgress(progress);

        if (stepSensor == null) {
            Toast.makeText(this, "No Step Sensor Found", Toast.LENGTH_SHORT).show();
            textViewSteps.setText("Step Counter Not Available");
        }

        // Pause/resume tracking toggle
        buttonPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(ispaused) {
                    ispaused = false;
                    buttonPause.setText("Pause");
                    startTime = System.currentTimeMillis() - timepaused;
                    timeHandler.postDelayed(timeRunnable, 0);
                } else {
                    ispaused = true;
                    buttonPause.setText("Resume");
                    timeHandler.removeCallbacks(timeRunnable);
                    timepaused = System.currentTimeMillis()-startTime;
                }
            }
        });

        // Setting the goal
        buttonSetGoal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input = editTextGoal.getText().toString();
                if (!input.isEmpty()) {
                    stepCountTarget = Integer.parseInt(input);
                    progressBar.setMax(stepCountTarget);
                    stepsGoalTextView.setText("Daily Steps target : " + stepCountTarget);
                    dbLink.saveStepGoal(stepCountTarget); // save goal to DB

                    // reload from DB (in case DB handles validation/formatting)
                    stepCountTarget = dbLink.getStepGoal();
                    stepsGoalTextView.setText("Daily Steps target : " + stepCountTarget);
                } else {
                    Toast.makeText(StepCounter.this, "Please enter a valid goal", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Reset tracking
        buttonReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stepCount = 0;
                textViewSteps.setText("Steps: 0");
                textViewDistance.setText("Distance: 0 km");
                progressBar.setProgress(0);
                progressBar.setMax(stepCountTarget);  // Reset progress bar max value
                startTime = System.currentTimeMillis();
                dbLink.resetSteps(); // clear stored steps
                Toast.makeText(StepCounter.this, "Tracking reset", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // only count steps when not paused
        if(!ispaused&&event.sensor.getType()==Sensor.TYPE_STEP_DETECTOR){
            stepCount += (int) event.values[0];

            textViewSteps.setText("Steps: " + stepCount);
            dbLink.saveStepWalked(stepCount); // store in DB

            Float distance = stepCount * stepLengthInmeters / 1000; // convert to KM
            textViewDistance.setText("Distance: " + String.format("%.2f", distance) + " km");
            dbLink.saveDistance(distance);

            int progress = (int) ((stepCount / (float) stepCountTarget) * 100);
            progressBar.setProgress(progress);

            // update time display in case it's delayed
            long elapsedMillis = System.currentTimeMillis() - startTime;
            int seconds = (int) (elapsedMillis / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            textViewTime.setText(String.format(Locale.getDefault(), "Time: %02d:%02d", minutes, seconds));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used but required to implement interface
    }

}
