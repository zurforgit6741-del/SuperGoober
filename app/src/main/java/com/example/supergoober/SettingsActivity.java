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

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "SuperGooberPrefs";
    public static final String KEY_BACKGROUND = "background_choice";

    private Spinner spBackgrounds;
    private TextView tvBackgroundDescription;
    private Button btnSaveSettings;

    private String[] backgroundOptions = {
            "Classic Mario Sky",
            "Cyberpunk Night City (Image 1)",
            "Japanese Countryside (Image 2)"
    };

    private String[] backgroundDescriptions = {
            "Classic bright sky blue background.",
            "Pixel art cyberpunk city at night with neon lights and moon.",
            "Pixel art Japanese countryside with sakura tree and torii gate."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), new OnInsetsListener());

        spBackgrounds = findViewById(R.id.spBackgrounds);
        tvBackgroundDescription = findViewById(R.id.tvBackgroundDescription);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                backgroundOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBackgrounds.setAdapter(adapter);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int currentBg = prefs.getInt(KEY_BACKGROUND, 0);
        if (currentBg >= 0 && currentBg < backgroundOptions.length) {
            spBackgrounds.setSelection(currentBg);
            tvBackgroundDescription.setText(backgroundDescriptions[currentBg]);
        }

        spBackgrounds.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < backgroundDescriptions.length) {
                    tvBackgroundDescription.setText(backgroundDescriptions[position]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnSaveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedPosition = spBackgrounds.getSelectedItemPosition();
                SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
                editor.putInt(KEY_BACKGROUND, selectedPosition);
                editor.apply();

                Toast.makeText(SettingsActivity.this, "Background Setting Saved!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private static class OnInsetsListener implements androidx.core.view.OnApplyWindowInsetsListener {
        @Override
        public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        }
    }
}
