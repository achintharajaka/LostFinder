package com.s22009967.lostfinder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends AppCompatActivity {

    // Initialize radio buttons for theme selection
    private RadioButton systemDefaultRadioButton, lightRadioButton, darkRadioButton;

    // SharedPreferences for storing theme preferences
    private SharedPreferences sharedPreferences;

    // Boolean flag to check if the activity is recreating
    private boolean isRecreating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize elements on layout
        ImageView notificationsBtn = findViewById(R.id.notifications);
        Button backToDashboardBtn = findViewById(R.id.back_to_dashboard);
        Button signOutBtn = findViewById(R.id.sign_out);
        Button viewInfoBtn = findViewById(R.id.viewInfoBtn);

        // Initialize RadioButtons
        systemDefaultRadioButton = findViewById(R.id.radioButton1);
        lightRadioButton = findViewById(R.id.radioButton2);
        darkRadioButton = findViewById(R.id.radioButton3);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("theme_prefs", MODE_PRIVATE);

        // Set the previously selected theme or default to system default
        int savedTheme = sharedPreferences.getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (savedTheme == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM) {
            systemDefaultRadioButton.setChecked(true);
        } else if (savedTheme == AppCompatDelegate.MODE_NIGHT_NO) {
            lightRadioButton.setChecked(true);
        } else if (savedTheme == AppCompatDelegate.MODE_NIGHT_YES) {
            darkRadioButton.setChecked(true);
        }

        // Set click listeners for RadioButtons
        RadioGroup themeRadioGroup = findViewById(R.id.themeRadioGroup);
        themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (isRecreating) return;
            int newTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            if (checkedId == R.id.radioButton2) { // Light
                newTheme = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (checkedId == R.id.radioButton3) { // Dark
                newTheme = AppCompatDelegate.MODE_NIGHT_YES;
            }
            saveThemePreference(newTheme);
            applyTheme(newTheme);
        });

        // Set click listeners for buttons
        notificationsBtn.setOnClickListener(view -> startActivity(new Intent(SettingsActivity.this, NotificationActivity.class)));
        backToDashboardBtn.setOnClickListener(view -> startActivity(new Intent(SettingsActivity.this, DashboardActivity.class)));
        viewInfoBtn.setOnClickListener(view -> startActivity(new Intent(SettingsActivity.this, ViewDetailsActivity.class)));

        signOutBtn.setOnClickListener(view -> {
            // Sign out the current user
            FirebaseAuth.getInstance().signOut();

            // Redirect to LoginActivity after sign out
            startActivity(new Intent(SettingsActivity.this, LoginActivity.class));
            // Finish the current activity to prevent the user from going back to it
            finish();
        });
    }

    // Method to save the selected theme preference
    private void saveThemePreference(int theme) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("theme", theme);
        editor.apply();
    }

    // Method to apply the theme and delay recreation
    private void applyTheme(int theme) {
        AppCompatDelegate.setDefaultNightMode(theme);
        isRecreating = true;
        new Handler().postDelayed(() -> {
            isRecreating = false;
            recreate();
        }, 500);
    }
}
