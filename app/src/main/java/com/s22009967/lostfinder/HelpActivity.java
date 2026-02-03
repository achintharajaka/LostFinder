package com.s22009967.lostfinder;

import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class HelpActivity extends AppCompatActivity {

    // UI components (VideoView)
    private VideoView videoView;

    // Firestore, and storage references
    private FirebaseStorage firebaseStorage;
    private StorageReference storageReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        // Initialize Firebase Storage
        firebaseStorage = FirebaseStorage.getInstance();
        storageReference = firebaseStorage.getReference().child("help/video_guide.mp4");

        // Initialize elements on layout
        ImageView settingsBtn = findViewById(R.id.settings);
        ImageView notificationsBtn = findViewById(R.id.notifications);
        Button backToDashboardBtn = findViewById(R.id.back_to_dashboard);
        videoView = findViewById(R.id.videoView);

        // Initialize media controller
        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        // Fetch video URL from Firebase Storage and play it
        storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
            videoView.setVideoURI(uri);
            videoView.start();
        }).addOnFailureListener(exception -> {
            // Handle any errors
        });

        // Set click listeners for buttons
        settingsBtn.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, SettingsActivity.class)));
        notificationsBtn.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, NotificationActivity.class)));
        backToDashboardBtn.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, DashboardActivity.class)));
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        setContentView(R.layout.activity_help);

        // Reinitialize video view and other elements on layout
        ImageView settingsBtn = findViewById(R.id.settings);
        ImageView notificationsBtn = findViewById(R.id.notifications);
        MediaController mediaController = new MediaController(this);
        Button backToDashboardBtn = findViewById(R.id.back_to_dashboard);

        videoView = findViewById(R.id.videoView);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);

        // Fetch video URL from Firebase Storage and play it
        storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
            int position = videoView.getCurrentPosition();
            boolean isPlaying = videoView.isPlaying();
            videoView.setVideoURI(uri);
            videoView.seekTo(position);
            if (isPlaying) {
                videoView.start();
            }
        }).addOnFailureListener(exception -> {
            // Handle any errors
        });

        // Set click listeners for buttons again
        settingsBtn.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, SettingsActivity.class)));
        notificationsBtn.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, NotificationActivity.class)));
        backToDashboardBtn.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, DashboardActivity.class)));
    }

    // Open link when click on the help link
    public void openHelpLink(View view) {
        String url = "https://youtu.be/7utn6hSzZMI";
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }
}
