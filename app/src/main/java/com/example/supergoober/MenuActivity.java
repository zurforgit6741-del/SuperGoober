package com.example.supergoober;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MenuActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView tvWelcome;
    private Spinner spLevels;
    private Button btnPlayGame;
    private Button btnSettings;
    private Button btnLogout;

    private String[] levelOptions = {
            "Level 1",
            "Level 2",
            "Level 3",
            "Level 4"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();
        tvWelcome = findViewById(R.id.tvWelcome);
        spLevels = findViewById(R.id.spLevels);
        btnPlayGame = findViewById(R.id.btnPlayGame);
        btnSettings = findViewById(R.id.btnSettings);
        btnLogout = findViewById(R.id.btnLogout);

        // Populate Spinner with levels
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                levelOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLevels.setAdapter(adapter);

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String displayName = currentUser.getDisplayName();
            if (displayName != null && !displayName.isEmpty()) {
                tvWelcome.setText("WELCOME, " + displayName.toUpperCase() + "!");
            } else if (currentUser.getEmail() != null) {
                String email = currentUser.getEmail();
                String namePart = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;
                tvWelcome.setText("WELCOME, " + namePart.toUpperCase() + "!");
            }
        }

        btnPlayGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int selectedLevel = spLevels.getSelectedItemPosition();
                int levelNumber = selectedLevel + 1;
                Toast.makeText(MenuActivity.this, "Level " + levelNumber + " is under construction!", Toast.LENGTH_SHORT).show();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MenuActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Toast.makeText(MenuActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MenuActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyBackgroundPicture();
    }

    private void applyBackgroundPicture() {
        SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        String savedBg = prefs.getString(SettingsActivity.KEY_BACKGROUND_NAME, "bg_default.png");

        View mainLayout = findViewById(R.id.main);
        if (mainLayout == null) {
            return;
        }

        if ("bg_cyberpunk.png".equals(savedBg)) {
            mainLayout.setBackgroundResource(R.drawable.bg_cyberpunk);
        } else if ("bg_countryside.png".equals(savedBg)) {
            mainLayout.setBackgroundResource(R.drawable.bg_countryside);
        } else if ("bg_desert.png".equals(savedBg)) {
            mainLayout.setBackgroundResource(R.drawable.bg_desert);
        } else if ("bg_floatingislands.png".equals(savedBg)) {
            mainLayout.setBackgroundResource(R.drawable.bg_floatingislands);
        } else {
            mainLayout.setBackgroundResource(R.drawable.bg_default);
        }
    }
}
