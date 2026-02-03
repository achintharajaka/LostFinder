package com.s22009967.lostfinder;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;

import java.util.List;

import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

public class ManagePostActivity extends AppCompatActivity {

    // Biometric authentication components
    BiometricPrompt biometricPrompt;
    BiometricPrompt.PromptInfo promptInfo;

    // Tag for logging messages in ManagePostActivity
    private static final String TAG = "ManagePostActivity";

    // Layout container for displaying posts
    private LinearLayout postsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_posts);

        // Initialize elements on layout
        ImageView settingsBtn = findViewById(R.id.settings);
        ImageView notificationsBtn = findViewById(R.id.notifications);
        Button backToDashboardBtn = findViewById(R.id.back_to_dashboard);
        postsLayout = findViewById(R.id.postsLayout);

        // Set click listeners for buttons
        settingsBtn.setOnClickListener(view -> startActivity(new Intent(ManagePostActivity.this, SettingsActivity.class)));
        notificationsBtn.setOnClickListener(view -> startActivity(new Intent(ManagePostActivity.this, NotificationActivity.class)));
        backToDashboardBtn.setOnClickListener(view -> startActivity(new Intent(ManagePostActivity.this, DashboardActivity.class)));

        // Retrieve and display user's posts
        retrieveUserPosts();

        // Set up biometric authentication
        setupBiometricAuthentication();
    }

    //Sets up biometric authentication
    private void setupBiometricAuthentication() {
        BiometricManager biometricManager = BiometricManager.from(this);
        switch (biometricManager.canAuthenticate()) {
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                Toast.makeText(getApplicationContext(), "Device doesn't have fingerprint hardware", Toast.LENGTH_LONG).show();
                return;
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                Toast.makeText(getApplicationContext(), "Fingerprint hardware is currently unavailable", Toast.LENGTH_LONG).show();
                return;
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                Toast.makeText(getApplicationContext(), "No fingerprint assigned", Toast.LENGTH_LONG).show();
                return;
            case BiometricManager.BIOMETRIC_SUCCESS:
                break;
        }

        // Executor for running tasks on the main thread
        Executor executor = ContextCompat.getMainExecutor(this);

        // Show prompt for biometric authentication
        biometricPrompt = new BiometricPrompt(ManagePostActivity.this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(getApplicationContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ManagePostActivity.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Toast.makeText(getApplicationContext(), "Authentication succeeded", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getApplicationContext(), "Authentication failed", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ManagePostActivity.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("LostFinder")
                .setDescription("Use FingerPrint To Access Dashboard")
                .setDeviceCredentialAllowed(true)
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    // Retrieve posts related to user
    private void retrieveUserPosts() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Retrieve posts from foundItems and lostItems collections
        db.collection("foundItems")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (DocumentSnapshot document : task.getResult()) {
                            createPostView(document, "foundItems");
                        }
                    } else {
                        Log.e(TAG, "Error getting user found items: ", task.getException());
                        Toast.makeText(ManagePostActivity.this, "Failed to retrieve your found items", Toast.LENGTH_SHORT).show();
                    }
                });

        db.collection("lostItems")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (DocumentSnapshot document : task.getResult()) {
                            createPostView(document, "lostItems");
                        }
                    } else {
                        Log.e(TAG, "Error getting user lost items: ", task.getException());
                        Toast.makeText(ManagePostActivity.this, "Failed to retrieve your lost items", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Create post view
    private void createPostView(DocumentSnapshot document, String collectionName) {
        // Inflate post layout
        LinearLayout postLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.item_post_manage, null);

        // Set post details
        TextView tvTitle = postLayout.findViewById(R.id.tvTitle);
        TextView tvType = postLayout.findViewById(R.id.tvType);
        TextView tvDescription = postLayout.findViewById(R.id.tvDescription);
        TextView tvLocation = postLayout.findViewById(R.id.tvLocation);
        TextView tvDateTime = postLayout.findViewById(R.id.tvDateTime);
        TextView tvColor = postLayout.findViewById(R.id.tvColor);
        LinearLayout mediaLayout = postLayout.findViewById(R.id.mediaLayout);
        Button btnEdit = postLayout.findViewById(R.id.btnEdit);
        Button btnDelete = postLayout.findViewById(R.id.btnDelete);

        tvTitle.setText(document.getString("title"));
        tvType.setText(document.getString("type"));
        tvDescription.setText(document.getString("description"));
        tvLocation.setText("Location: " + document.getString("location"));
        tvDateTime.setText("Date and Time: " + document.getString("dateTime"));
        tvColor.setText("Color: " + document.getString("color"));

        // Retrieve media URLs
        List<String> mediaUrls = (List<String>) document.get("media");
        if (mediaUrls != null) {
            for (String url : mediaUrls) {
                ImageView imageView = new ImageView(this);
                imageView.setLayoutParams(new LinearLayout.LayoutParams(
                        200, 200)); // Set fixed size
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Picasso.get().load(url).into(imageView);

                // Set click listener to expand the image
                imageView.setOnClickListener(v -> showExpandedImage(url));

                mediaLayout.addView(imageView);
            }
        }

        // Add click listener for edit button
        btnEdit.setOnClickListener(v -> {
            Intent editIntent = new Intent(ManagePostActivity.this, EditPostActivity.class);
            editIntent.putExtra("postId", document.getId());
            editIntent.putExtra("collectionName", collectionName);
            startActivity(editIntent);
        });

        // Add click listener for delete button
        btnDelete.setOnClickListener(v -> deletePost(document.getId(), collectionName));

        // Add post view to posts layout
        postsLayout.addView(postLayout);
    }

    // Method to show expanded image in a dialog
    private void showExpandedImage(String url) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_expanded_image);

        ImageView expandedImageView = dialog.findViewById(R.id.expandedImageView);
        ImageButton closeButton = dialog.findViewById(R.id.closeButton); // Get close button

        Picasso.get().load(url).into(expandedImageView);

        closeButton.setOnClickListener(v -> dialog.dismiss()); // Close on button click
        dialog.show();
    }

    // Method to delete item
    private void deletePost(String postId, String collectionName) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(collectionName).document(postId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ManagePostActivity.this, "Post deleted successfully", Toast.LENGTH_SHORT).show();
                    // Refresh the activity to update the list
                    recreate();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting post: ", e);
                    Toast.makeText(ManagePostActivity.this, "Failed to delete post", Toast.LENGTH_SHORT).show();
                });
    }
}
