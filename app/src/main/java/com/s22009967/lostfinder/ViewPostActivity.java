package com.s22009967.lostfinder;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import android.app.Dialog;
import android.widget.LinearLayout.LayoutParams;

import java.util.List;

public class ViewPostActivity extends AppCompatActivity {

    // Tag for logging messages in ViewPostActivity
    private static final String TAG = "ViewPostActivity";

    // Layout container for displaying posts
    private LinearLayout postsLayout;

    // ImageViews for settings and notifications buttons
    private ImageView settingsBtn;
    private ImageView notificationsBtn;

    // Button to navigate back to the dashboard
    private Button backToDashboardBtn;



    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_posts);

        // Initialize views
        postsLayout = findViewById(R.id.postsLayout);
        settingsBtn = findViewById(R.id.settings);
        notificationsBtn = findViewById(R.id.notifications);
        backToDashboardBtn = findViewById(R.id.back_to_dashboard);

        // Set click listeners for buttons
        settingsBtn.setOnClickListener(view -> startActivity(new Intent(ViewPostActivity.this, SettingsActivity.class)));
        notificationsBtn.setOnClickListener(view -> startActivity(new Intent(ViewPostActivity.this, NotificationActivity.class)));
        backToDashboardBtn.setOnClickListener(view -> startActivity(new Intent(ViewPostActivity.this, DashboardActivity.class)));

        // Retrieve posts from Firestore
        retrievePosts("lostItems");
        retrievePosts("foundItems");
    }

    // Method to load profile picture from Firebase Storage
    private void loadProfilePicture(String userId, ImageView imageView) {
        StorageReference storageReference = FirebaseStorage.getInstance().getReference();
        StorageReference profileRef = storageReference.child("users/" + userId + "/profile.jpg");
        profileRef.getDownloadUrl().addOnSuccessListener(uri -> Picasso.get().load(uri).into(imageView))
                .addOnFailureListener(e -> Toast.makeText(ViewPostActivity.this, "Profile Picture Receive Error", Toast.LENGTH_SHORT).show());
    }

    // Method to retrieve posts from a specific collection
    private void retrievePosts(String collectionName) {
        FirebaseFirestore.getInstance().collection(collectionName)
                .orderBy("postedTimestamp", Query.Direction.DESCENDING) // Order by postedTimestamp in descending order
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Create a post view for each document
                            createPostView(document);
                        }
                    } else {
                        Log.e(TAG, "Error getting documents from " + collectionName + ": ", task.getException());
                        Toast.makeText(ViewPostActivity.this, "Failed to retrieve posts from " + collectionName, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Method to create a post view
    private void createPostView(QueryDocumentSnapshot document) {
        // Inflate post layout
        LinearLayout postLayout = (LinearLayout) getLayoutInflater().inflate(R.layout.item_post, null);

        // Set post details
        TextView tvTitle = postLayout.findViewById(R.id.tvTitle);
        TextView tvType = postLayout.findViewById(R.id.tvType);
        TextView tvDescription = postLayout.findViewById(R.id.tvDescription);
        TextView tvLocation = postLayout.findViewById(R.id.tvLocation);
        TextView tvDateTime = postLayout.findViewById(R.id.tvDateTime);
        TextView tvColor = postLayout.findViewById(R.id.tvColor);
        LinearLayout mediaLayout = postLayout.findViewById(R.id.mediaLayout);
        Button btnViewContactDetails = postLayout.findViewById(R.id.btnViewContactDetails);

        tvTitle.setText(document.getString("title"));
        tvType.setText(document.getString("type"));
        tvDescription.setText(document.getString("description"));
        tvLocation.setText("Location (Click to Get Directions):   " + document.getString("location"));
        tvDateTime.setText("Date and Time:   " + document.getString("dateTime"));
        tvColor.setText("Color:   " + document.getString("color"));

        // Set the text with bold label for tvDateTime
        String dateTimeLabel = "Date and Time:   ";
        String dateTimeValue = document.getString("dateTime");
        SpannableStringBuilder dateTimeBuilder = new SpannableStringBuilder();
        dateTimeBuilder.append(dateTimeLabel, new StyleSpan(android.graphics.Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        dateTimeBuilder.append(dateTimeValue);
        tvDateTime.setText(dateTimeBuilder);

        // Set the text with bold label for tvColor
        String colorLabel = "Color:   ";
        String colorValue = document.getString("color");
        SpannableStringBuilder colorBuilder = new SpannableStringBuilder();
        colorBuilder.append(colorLabel, new StyleSpan(android.graphics.Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        colorBuilder.append(colorValue);
        tvColor.setText(colorBuilder);

        // Set tag for location text view
        tvLocation.setTag(document.getString("location"));

        // Add click listener for location
        tvLocation.setOnClickListener(v -> {
            String location = (String) v.getTag();
            openMapForLocation(location);
        });

        // Retrieve media URLs
        List<String> mediaUrls = (List<String>) document.get("media");
        if (mediaUrls != null) {
            // Set fixed size for each image view
            int imageSize = getResources().getDimensionPixelSize(R.dimen.image_size); // Define in dimens.xml

            LinearLayout.LayoutParams mediaLayoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, // Adjust width to WRAP_CONTENT
                    imageSize // Fixed height based on dimension resource
            );

            mediaLayoutParams.setMargins(0, 0, 16, 0); // Add right margin

            for (String url : mediaUrls) {
                ImageView imageView = new ImageView(this);
                imageView.setLayoutParams(mediaLayoutParams);
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

                // Load image using Picasso
                Picasso.get().load(url).resize(imageSize, imageSize).centerCrop().into(imageView);

                // Set click listener to expand the image
                imageView.setOnClickListener(v -> showExpandedImage(url));

                mediaLayout.addView(imageView);
            }
        }

        // Add click listener for contact details button
        btnViewContactDetails.setOnClickListener(v -> showContactDetailsPopup(document));

        // Add bottom margin to the post layout
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 0, 0, 16);
        postLayout.setLayoutParams(layoutParams);

        // Add post view to posts layout
        postsLayout.addView(postLayout);
    }

    // Method to show expanded image in a dialog
    private void showExpandedImage(String url) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_expanded_image);

        ImageView expandedImageView = dialog.findViewById(R.id.expandedImageView);
        ImageButton closeButton = dialog.findViewById(R.id.closeButton);
        ImageButton downloadButton = dialog.findViewById(R.id.downloadButton);

        Picasso.get().load(url).into(expandedImageView);

        closeButton.setOnClickListener(v -> dialog.dismiss()); // Close on button click

        downloadButton.setOnClickListener(v -> showDownloadPrompt(url));

        dialog.show();
    }


    // Method to show a prompt and save image to gallery
    private void showDownloadPrompt(String url) {
        new AlertDialog.Builder(this)
                .setTitle("Save Image")
                .setMessage("Do you want to save this image to the gallery?")
                .setPositiveButton("Yes", (dialog, which) -> saveImageToGallery(url))
                .setNegativeButton("No", null)
                .show();
    }

    // Method to save image to gallery
    private void saveImageToGallery(String url) {
        Picasso.get().load(url).into(new com.squareup.picasso.Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                String savedImageURL = MediaStore.Images.Media.insertImage(
                        getContentResolver(),
                        bitmap,
                        "LostFinder Image",
                        "Image from LostFinder app"
                );

                if (savedImageURL != null) {
                    Toast.makeText(ViewPostActivity.this, "Image saved to gallery", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ViewPostActivity.this, "Failed to save image", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                Toast.makeText(ViewPostActivity.this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {
                // Do nothing
            }
        });
    }

    // Method to show contact details in a popup
    private void showContactDetailsPopup(QueryDocumentSnapshot document) {
        // Inflate the popup layout
        View popupView = LayoutInflater.from(this).inflate(R.layout.popup_contact_details, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(popupView);
        AlertDialog dialog = builder.create();

        // Initialize popup views
        TextView tvContactName = popupView.findViewById(R.id.tvContactName);
        TextView tvContactPhone = popupView.findViewById(R.id.tvContactPhone);
        TextView tvContactEmail = popupView.findViewById(R.id.tvContactEmail);
        TextView tvContactLocation = popupView.findViewById(R.id.tvContactLocation);
        TextView tvContactNID = popupView.findViewById(R.id.tvContactNID);
        TextView tvContactGender = popupView.findViewById(R.id.tvContactGender);
        TextView tvContactBirthday = popupView.findViewById(R.id.tvContactBirthday);
        ImageView profilePic = popupView.findViewById(R.id.profilePic);  // Changed to popupView.findViewById

        // Load the profile picture
        String contactUserId = document.getString("userId");
        if (contactUserId != null) {
            loadProfilePicture(contactUserId, profilePic);
        }

        // Helper method to format the text
        tvContactName.setText(formatText("Name: ", document.getString("contactDetails.fName")));
        tvContactPhone.setText(formatText("Phone: ", document.getString("contactDetails.phone")));
        tvContactEmail.setText(formatText("Email: ", document.getString("contactDetails.email")));
        tvContactLocation.setText(formatText("Location: ", document.getString("contactDetails.location")));
        tvContactNID.setText(formatText("NID: ", document.getString("contactDetails.nid")));
        tvContactGender.setText(formatText("Gender: ", document.getString("contactDetails.gender")));
        tvContactBirthday.setText(formatText("Birthday: ", document.getString("contactDetails.birthday")));

        // Click listeners for phone, email, and location
        tvContactPhone.setOnClickListener(v -> {
            String phone = document.getString("contactDetails.phone");
            openDialPad(phone);
        });

        tvContactEmail.setOnClickListener(v -> {
            String email = document.getString("contactDetails.email");
            openEmailApp(email);
        });

        tvContactLocation.setOnClickListener(v -> {
            String location = document.getString("contactDetails.location");
            openMapForLocation(location);
        });

        dialog.show();
    }


    // Helper method to format text with bold label
    private SpannableStringBuilder formatText(String label, String value) {
        SpannableStringBuilder builder = new SpannableStringBuilder();
        builder.append(label, new StyleSpan(android.graphics.Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        builder.append(value);
        return builder;
    }

    // Method to open Google Maps for the location
    public void openMapForLocation(String location) {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + location);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Google Maps app not found", Toast.LENGTH_SHORT).show();
        }
    }

    // Method to open dial pad with the phone number
    private void openDialPad(String phone) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phone));
        startActivity(intent);
    }

    // Method to open email app with the email address pre-filled
    private void openEmailApp(String email) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + email));
        startActivity(intent);
    }
}
