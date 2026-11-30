package com.example.supergoober;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "SuperGooberPrefs";
    public static final String KEY_BACKGROUND_NAME = "background_name";

    private Spinner spBackgrounds;
    private TextView tvSelectedBackground;
    private Button btnSaveSettings;

    private ArrayList<String> backgroundList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        spBackgrounds = findViewById(R.id.spBackgrounds);
        tvSelectedBackground = findViewById(R.id.tvSelectedBackground);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);

        // Add background picture names to ArrayList
        backgroundList = new ArrayList<>();
        backgroundList.add("bg_default.png");
        backgroundList.add("bg_cyberpunk.png");
        backgroundList.add("bg_countryside.png");
        backgroundList.add("bg_desert.png");
        backgroundList.add("bg_floatingislands.png");

        // Set up ArrayAdapter for the Spinner using the ArrayList
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                backgroundList
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBackgrounds.setAdapter(adapter);

        // Load saved String background name from SharedPreferences (default is bg_default.png)
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedBackground = prefs.getString(KEY_BACKGROUND_NAME, "bg_default.png");

        // Apply saved background image
        applyBackgroundPicture(savedBackground);

        // Find position of saved background String in the ArrayList
        int defaultIndex = backgroundList.indexOf(savedBackground);
        if (defaultIndex >= 0) {
            spBackgrounds.setSelection(defaultIndex);
            tvSelectedBackground.setText("Current: " + savedBackground);
        }

        // Listener when user picks a background from Spinner
        spBackgrounds.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String chosenBackground = backgroundList.get(position);
                tvSelectedBackground.setText("Current: " + chosenBackground);
                applyBackgroundPicture(chosenBackground);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Save button click listener
        btnSaveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = spBackgrounds.getSelectedItemPosition();
                String selectedBackground = backgroundList.get(position);

                // Save selected String name to SharedPreferences
                SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
                editor.putString(KEY_BACKGROUND_NAME, selectedBackground);
                editor.apply();

                Toast.makeText(SettingsActivity.this, "Background Saved: " + selectedBackground, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void applyBackgroundPicture(String bgName) {
        View mainLayout = findViewById(R.id.main);
        if (mainLayout == null) {
            return;
        }

        if (bgName != null && bgName.equals("bg_cyberpunk.png")) {
            mainLayout.setBackgroundResource(R.drawable.bg_cyberpunk);
        } else if (bgName != null && bgName.equals("bg_countryside.png")) {
            mainLayout.setBackgroundResource(R.drawable.bg_countryside);
        } else if (bgName != null && bgName.equals("bg_desert.png")) {
            mainLayout.setBackgroundResource(R.drawable.bg_desert);
        } else if (bgName != null && bgName.equals("bg_floatingislands.png")) {
            mainLayout.setBackgroundResource(R.drawable.bg_floatingislands);
        } else {
            mainLayout.setBackgroundResource(R.drawable.bg_default);
        }
    }
}
