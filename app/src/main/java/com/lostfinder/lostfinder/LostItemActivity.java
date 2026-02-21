package com.lostfinder;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LostItemActivity extends AppCompatActivity {

    // Request codes for intents
    private static final int REQUEST_CODE_IMAGE = 100;
    private static final int REQUEST_CODE_LOCATION = 101;

    // UI components
    private EditText etTitle, etDescription;
    private Button btnAddImages, btnAddLocation, btnAddTimeDate, btnChangeContactDetails, postBtn, backToDashboard,
            btnAddColors;
    private LinearLayout linearLayoutImages;
    private TextView tvLocation, tvDateTime, tvColor;

    // Data lists and variables
    private List<Uri> mediaUriList = new ArrayList<>();
    private String selectedLocation;
    private String selectedDateTime;
    private String selectedColor;
    private Map<String, String> contactDetails = new HashMap<>();

    // Firebase references
    private DatabaseReference databaseReference;
    private StorageReference storageReference;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore fStore;
    private String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lost_items);

        // Initialize UI components
        ImageView settingsBtn = findViewById(R.id.settings);
        ImageView notificationsBtn = findViewById(R.id.notifications);
        backToDashboard = findViewById(R.id.back_to_dashboard);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnAddImages = findViewById(R.id.btnAddImages);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        btnAddTimeDate = findViewById(R.id.btnAddTimeDate);
        btnChangeContactDetails = findViewById(R.id.btnChangeContactDetails);
        postBtn = findViewById(R.id.postBtn);
        btnAddColors = findViewById(R.id.btnAddColors);
        linearLayoutImages = findViewById(R.id.linearLayoutImages);
        tvLocation = findViewById(R.id.tvLocation);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvColor = findViewById(R.id.tvColor);

        // Initialize Firebase references
        databaseReference = FirebaseDatabase.getInstance().getReference("LostItems");
        storageReference = FirebaseStorage.getInstance().getReference("LostItemsMedia");
        firebaseAuth = FirebaseAuth.getInstance();
        userID = firebaseAuth.getCurrentUser().getUid();
        fStore = FirebaseFirestore.getInstance();

        // Set click listeners for buttons
        settingsBtn
                .setOnClickListener(view -> startActivity(new Intent(LostItemActivity.this, SettingsActivity.class)));
        notificationsBtn.setOnClickListener(
                view -> startActivity(new Intent(LostItemActivity.this, NotificationActivity.class)));
        backToDashboard
                .setOnClickListener(view -> startActivity(new Intent(LostItemActivity.this, DashboardActivity.class)));

        btnAddImages.setOnClickListener(v -> openImagePicker());
        btnAddLocation.setOnClickListener(v -> openLocationPicker());
        btnAddTimeDate.setOnClickListener(v -> openDateTimePicker());
        btnChangeContactDetails.setOnClickListener(v -> changeContactDetails());
        postBtn.setOnClickListener(v -> postLostItem());
        btnAddColors.setOnClickListener(v -> showColorSelectionMenu());

        // Fetch user contact details
        fetchUserContactDetails();
    }

    // Fetch contact details from Firestore
    private void fetchUserContactDetails() {
        DocumentReference docRef = fStore.collection("users").document(userID);
        docRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    contactDetails.put("birthday", document.getString("birthday"));
                    contactDetails.put("email", document.getString("email"));
                    contactDetails.put("fName", document.getString("fName"));
                    contactDetails.put("gender", document.getString("gender"));
                    contactDetails.put("location", document.getString("location"));
                    contactDetails.put("nid", document.getString("nid"));
                    contactDetails.put("phone", document.getString("phone"));
                    // Fetch and store the profile picture URL
                    loadProfilePicture();
                } else {
                    Toast.makeText(LostItemActivity.this, "No contact details found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Exception eObj = task.getException();
                String errorMsg = eObj != null ? eObj.getMessage() : "Unknown error occurred";
                Toast.makeText(LostItemActivity.this, "Failed to retrieve contact details: " + errorMsg,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Load profile picture URL from Firebase Storage
    private void loadProfilePicture() {
        StorageReference profileRef = storageReference.child("users/" + userID + "/profile.jpg");
        profileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                contactDetails.put("profilePicUrl", uri.toString());
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == REQUEST_CODE_IMAGE) {
                handleImageResult(data);
            } else if (requestCode == REQUEST_CODE_LOCATION) {
                handleLocationResult(data);
            }
        }
    }

    // Open gallery for select media
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(intent, "Select Pictures"), REQUEST_CODE_IMAGE);
    }

    // Open maps to select location
    private void openLocationPicker() {
        Intent intent = new Intent(LostItemActivity.this, MapsActivity.class);
        startActivityForResult(intent, REQUEST_CODE_LOCATION);
    }

    // Select date and time
    private void openDateTimePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view1, hourOfDay, minute) -> {
                calendar.set(year, month, dayOfMonth, hourOfDay, minute);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                selectedDateTime = sdf.format(calendar.getTime());
                tvDateTime.setText("Date and Time: " + selectedDateTime);
                Toast.makeText(this, "Date and Time selected: " + selectedDateTime, Toast.LENGTH_SHORT).show();
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePickerDialog.show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    // Code to retrieve and change contact details
    private void changeContactDetails() {
        // Fetch email and phone directly from Firestore
        DocumentReference docRef = fStore.collection("users").document(userID);
        docRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    String email = document.getString("email");
                    String phone = document.getString("phone");
                    showContactDetailsDialog(email, phone);
                } else {
                    Toast.makeText(LostItemActivity.this, "No contact details found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Exception eObj = task.getException();
                String errorMsg = eObj != null ? eObj.getMessage() : "Unknown error occurred";
                Toast.makeText(LostItemActivity.this, "Failed to retrieve contact details: " + errorMsg,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Show contact details dialog
    private void showContactDetailsDialog(String email, String phone) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_contact_details, null);
        builder.setView(dialogView);

        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        etEmail.setText(email != null ? email : "");
        etPhone.setText(phone != null ? phone : "");

        AlertDialog alertDialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String updatedEmail = etEmail.getText().toString().trim();
            String updatedPhone = etPhone.getText().toString().trim();

            // Save updated email and phone to Firestore
            contactDetails.put("email", updatedEmail);
            contactDetails.put("phone", updatedPhone);

            alertDialog.dismiss();
        });

        alertDialog.show();
    }

    // Select media
    private void handleImageResult(Intent data) {
        if (data.getClipData() != null) {
            int count = data.getClipData().getItemCount();
            for (int i = 0; i < count; i++) {
                Uri mediaUri = data.getClipData().getItemAt(i).getUri();
                mediaUriList.add(mediaUri);
                addImageView(mediaUri);
            }
        } else if (data.getData() != null) {
            Uri mediaUri = data.getData();
            mediaUriList.add(mediaUri);
            addImageView(mediaUri);
        }
    }

    // Select and view location details
    private void handleLocationResult(Intent data) {
        double latitude = data.getDoubleExtra("latitude", 0);
        double longitude = data.getDoubleExtra("longitude", 0);
        selectedLocation = latitude + ", " + longitude;
        tvLocation.setText("Location: " + selectedLocation);
        Toast.makeText(this, "Location selected: " + selectedLocation, Toast.LENGTH_SHORT).show();
    }

    // View on a linear selected media on layout
    private void addImageView(Uri uri) {
        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        imageView.setLayoutParams(layoutParams);
        imageView.setImageURI(uri);
        imageView.setOnClickListener(v -> {
            mediaUriList.remove(uri);
            linearLayoutImages.removeView(imageView);
        });
        linearLayoutImages.addView(imageView);
    }

    // Store lost items details in Firebase
    private void postLostItem() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || mediaUriList.isEmpty() || selectedLocation == null
                || selectedDateTime == null || selectedColor == null) {
            Toast.makeText(this, "Please fill all the details", Toast.LENGTH_SHORT).show();
            return;
        }

        String postId = databaseReference.push().getKey(); // generates a unique ID

        if (postId == null) {
            Toast.makeText(this, "Failed to generate post ID", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> postMap = new HashMap<>();
        postMap.put("title", title);
        postMap.put("description", description);
        postMap.put("location", selectedLocation);
        postMap.put("dateTime", selectedDateTime);
        postMap.put("contactDetails", contactDetails);
        postMap.put("userId", userID);
        postMap.put("type", "Lost Item");
        postMap.put("color", selectedColor);
        postMap.put("postedTimestamp", FieldValue.serverTimestamp());

        fStore.collection("lostItems").document(postId).set(postMap).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                uploadMediaFiles(postId);
            } else {
                Exception eObj = task.getException();
                String errorMsg = eObj != null ? eObj.getMessage() : "Unknown error occurred";
                Toast.makeText(LostItemActivity.this, "Failed to post item: " + errorMsg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Upload media files to firebase
    private void uploadMediaFiles(String postId) {
        for (Uri uri : mediaUriList) {
            StorageReference fileRef = storageReference.child(postId).child(uri.getLastPathSegment());
            fileRef.putFile(uri)
                    .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri1 -> {
                        fStore.collection("lostItems").document(postId)
                                .update("media", FieldValue.arrayUnion(uri1.toString()))
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        Log.d("Firebase", "Media URL added to Firestore: " + uri1.toString());
                                    } else {
                                        Exception eObj = task.getException();
                                        String errorMsg = eObj != null ? eObj.getMessage() : "Unknown error occurred";
                                        Log.e("Firebase", "Failed to add media URL: " + errorMsg);
                                    }
                                });
                    })).addOnFailureListener(e -> Log.e("Firebase", "Failed to upload file: " + e.getMessage()));
        }

        Toast.makeText(this, "Lost item posted successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    // Color selecting menu
    private void showColorSelectionMenu() {
        String[] colors = { "Red", "Blue", "Green", "Yellow", "Black", "White", "Orange", "Purple", "Other" };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select a Color");

        builder.setItems(colors, (dialog, which) -> {
            selectedColor = colors[which];
            tvColor.setText("Color: " + selectedColor);
        });

        builder.show();
    }
}
