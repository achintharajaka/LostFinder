package com.lostfinder;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EditDetailsActivity extends AppCompatActivity {

    // UI elements
    Button backToViewBtn, updateBtn, editLocationBtn;
    ImageView profilePic, notificationsBtn, settingsBtn;
    Spinner genderSpinner;
    TextView dobTextView, locationTextView;
    EditText editFName, editEmail, editPhone;

    // Firebase
    FirebaseAuth fAuth;
    FirebaseFirestore fStore;
    FirebaseUser user;
    StorageReference storageReference;
    String userId;

    private DatePickerDialog.OnDateSetListener datePickerListener;
    private static final int MAP_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_details);

        // Initialize UI elements
        notificationsBtn = findViewById(R.id.notifications);
        backToViewBtn = findViewById(R.id.back_to_view);
        profilePic = findViewById(R.id.profilePic);
        updateBtn = findViewById(R.id.updateBtn);
        settingsBtn = findViewById(R.id.settings);
        editFName = findViewById(R.id.editFName);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        editLocationBtn = findViewById(R.id.editLocationBtn);
        locationTextView = findViewById(R.id.locationTextView);
        dobTextView = findViewById(R.id.dob_text);

        // Initialize Firebase
        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference();
        user = fAuth.getCurrentUser();
        userId = user.getUid();

        // Load profile picture from Firebase Storage
        loadProfilePicture();

        // Preload user data from Firestore
        preloadUserData();

        // Handle notifications button click
        notificationsBtn.setOnClickListener(
                view -> startActivity(new Intent(EditDetailsActivity.this, NotificationActivity.class)));

        // Handle back to view button click
        backToViewBtn.setOnClickListener(
                view -> startActivity(new Intent(EditDetailsActivity.this, ViewDetailsActivity.class)));

        // Handle back to settings button click
        settingsBtn.setOnClickListener(
                view -> startActivity(new Intent(EditDetailsActivity.this, SettingsActivity.class)));

        // Handle profile picture click to open gallery
        profilePic.setOnClickListener(v -> {
            Intent openGalleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(openGalleryIntent, 1000);
        });

        // Initialize gender spinner and DOB TextView
        genderSpinner = findViewById(R.id.gender_spinner);
        dobTextView = findViewById(R.id.dob_text);

        // Create an ArrayAdapter using the string array and a default spinner layout
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.gender_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genderSpinner.setAdapter(adapter);

        // Initialize DatePicker dialog listener
        datePickerListener = (view, year, month, dayOfMonth) -> {
            String date = dayOfMonth + "/" + (month + 1) + "/" + year;
            dobTextView.setText(date);
        };

        // Set onClickListener for DOB TextView
        dobTextView.setOnClickListener(v -> showDatePickerDialog());

        // Set onClickListener for edit location button
        editLocationBtn.setOnClickListener(v -> openMapForLocation());

        // Set onClickListener for update button
        updateBtn.setOnClickListener(v -> {
            // Get selected gender
            String selectedGender = genderSpinner.getSelectedItem().toString();
            // Get selected date from TextView
            String selectedDate = dobTextView.getText().toString();
            // Get location details
            String location = locationTextView.getText().toString();
            // Update details in Firestore
            updateDetails(selectedGender, selectedDate, location);
        });
    }

    // Preload user data from Firestore
    private void preloadUserData() {
        fStore.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String fName = documentSnapshot.getString("fName");
                String email = documentSnapshot.getString("email");
                String phone = documentSnapshot.getString("phone");
                String gender = documentSnapshot.getString("gender");
                String birthday = documentSnapshot.getString("birthday");
                String location = documentSnapshot.getString("location");

                editFName.setText(fName);
                editEmail.setText(email);
                editPhone.setText(phone);
                locationTextView.setText(location);

                if (birthday != null && !birthday.isEmpty()) {
                    dobTextView.setText(birthday);
                } else {
                    dobTextView.setText("Click here to set birthday");
                }

                if (gender != null) {
                    ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) genderSpinner.getAdapter();
                    int position = adapter.getPosition(gender);
                    genderSpinner.setSelection(position);
                }
            }
        }).addOnFailureListener(
                e -> Toast.makeText(EditDetailsActivity.this, "Failed to load user data", Toast.LENGTH_SHORT).show());
    }

    // Update user details in Firestore
    private void updateDetails(String selectedGender, String selectedDate, String location) {
        String newName = editFName.getText().toString().trim();
        String newEmail = editEmail.getText().toString().trim();
        String newPhone = editPhone.getText().toString().trim();

        // Update data
        Map<String, Object> userDetails = new HashMap<>();
        userDetails.put("gender", selectedGender);
        userDetails.put("birthday", selectedDate);
        userDetails.put("location", location);
        userDetails.put("fName", newName);
        userDetails.put("email", newEmail);
        userDetails.put("phone", newPhone);

        fStore.collection("users").document(userId)
                .update(userDetails)
                .addOnSuccessListener(aVoid -> Toast
                        .makeText(EditDetailsActivity.this, "Details updated successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast
                        .makeText(EditDetailsActivity.this, "Failed to update details", Toast.LENGTH_SHORT).show());
    }

    // Load profile picture from Firebase Storage
    private void loadProfilePicture() {
        StorageReference profileRef = storageReference.child("users/" + userId + "/profile.jpg");
        profileRef.getDownloadUrl().addOnSuccessListener(uri -> Picasso.get().load(uri).into(profilePic))
                .addOnFailureListener(e -> Toast
                        .makeText(EditDetailsActivity.this, "Profile Picture Receive Error", Toast.LENGTH_SHORT)
                        .show());
    }

    // Handle result from selecting image from gallery
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1000 && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            uploadImageToFirebase(imageUri);
        } else if (requestCode == MAP_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            // Handle result from map activity
            double latitude = data.getDoubleExtra("latitude", 0);
            double longitude = data.getDoubleExtra("longitude", 0);
            getAddressFromLocation(latitude, longitude);
        }
    }

    // Upload selected image to Firebase Storage
    private void uploadImageToFirebase(Uri imageUri) {
        StorageReference fileRef = storageReference.child("users/" + userId + "/profile.jpg");
        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> Picasso.get().load(uri).into(profilePic)))
                .addOnFailureListener(e -> Toast
                        .makeText(EditDetailsActivity.this, "Profile Picture Upload Failed", Toast.LENGTH_SHORT)
                        .show());
    }

    // Show DatePicker dialog
    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                datePickerListener,
                year,
                month,
                dayOfMonth);
        datePickerDialog.show();
    }

    // Open Google Maps activity for selecting location
    private void openMapForLocation() {
        Intent mapIntent = new Intent(this, MapsActivity.class);
        startActivityForResult(mapIntent, MAP_REQUEST_CODE);
    }

    // Get address from latitude and longitude
    private void getAddressFromLocation(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (!addresses.isEmpty()) {
                Address address = addresses.get(0);
                String location = address.getAddressLine(0);
                locationTextView.setText(location);
            } else {
                locationTextView.setText("Address not found");
            }
        } catch (IOException e) {
            android.util.Log.e("EditDetailsActivity", "Geocoding failed", e);
            locationTextView.setText("Error getting address");
        }
    }
}
