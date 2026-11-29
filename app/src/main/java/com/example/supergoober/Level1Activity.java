package com.example.supergoober;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Level1Activity extends AppCompatActivity {

    private Level1View level1View;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Create Level1View in simple Java
        level1View = new Level1View(this);
        setContentView(level1View);

        ViewCompat.setOnApplyWindowInsetsListener(level1View, new OnInsetsListener());
    }

    private class OnInsetsListener implements androidx.core.view.OnApplyWindowInsetsListener {
        @Override
        public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (level1View != null) {
            level1View.stopLoop();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (level1View != null) {
            level1View.startLoop();
        }
    }
}
