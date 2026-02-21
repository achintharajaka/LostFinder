package com.lostfinder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize elements on layout
        ImageView settingsBtn = findViewById(R.id.settings);
        ImageView notificationsBtn = findViewById(R.id.notifications);
        ImageView helpBtn = findViewById(R.id.help);
        MaterialCardView smartSearch = findViewById(R.id.smartSearchLayout);
        MaterialCardView lostItem = findViewById(R.id.lostItemLayout);
        MaterialCardView foundItem = findViewById(R.id.foundItemLayout);
        MaterialCardView posts = findViewById(R.id.postsLayout);
        MaterialCardView myPosts = findViewById(R.id.myPostsLayout);

        // Set click listeners for buttons
        settingsBtn
                .setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, SettingsActivity.class)));
        notificationsBtn.setOnClickListener(
                view -> startActivity(new Intent(DashboardActivity.this, NotificationActivity.class)));
        helpBtn.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, HelpActivity.class)));
        smartSearch.setOnClickListener(
                view -> startActivity(new Intent(DashboardActivity.this, SmartSearchActivity.class)));
        lostItem.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, LostItemActivity.class)));
        foundItem
                .setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, FoundItemActivity.class)));
        posts.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, ViewPostActivity.class)));
        myPosts.setOnClickListener(view -> startActivity(new Intent(DashboardActivity.this, ManagePostActivity.class)));
    }
}
