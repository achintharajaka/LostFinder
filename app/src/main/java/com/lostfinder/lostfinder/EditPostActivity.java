package com.lostfinder;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditPostActivity extends AppCompatActivity {

    // Tag for logging
    private static final String TAG = "EditPostActivity";

    // Request codes for location picker and gallery
    private static final int REQUEST_CODE_LOCATION = 101;
    private static final int REQUEST_CODE_GALLERY = 102;

    // UI components
    private EditText etTitle, etDescription;
    private Button btnAddLocation, btnAddTimeDate, btnChangeContactDetails, btnSave, btnAddColors, btnToManagePosts,
            btnAddMedia;
    private LinearLayout linearLayoutImages;
    private TextView tvLocation, tvDateTime, tvColor;

    // Variables to store selected location, date/time, and color
    private String selectedLocation;
    private String selectedDateTime;
    private String selectedColor;

    // Map to store contact details
    private Map<String, String> contactDetails = new HashMap<>();

    // List to store image URLs and ImageAdapter for displaying images
    private List<String> imageURLs = new ArrayList<>();
    private ImageAdapter imageAdapter;

    // Firebase authentication, Firestore, and storage references
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore fStore;
    private StorageReference storageReference;

    // User ID and post ID
    private String userID;
    private String postId, collectionName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_post);

        // Initialize UI components
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnAddLocation = findViewById(R.id.btnAddLocation);
        btnAddTimeDate = findViewById(R.id.btnAddTimeDate);
        btnChangeContactDetails = findViewById(R.id.btnChangeContactDetails);
        btnSave = findViewById(R.id.btnSave);
        btnAddColors = findViewById(R.id.btnAddColors);
        btnToManagePosts = findViewById(R.id.btnToManagePosts);
        btnAddMedia = findViewById(R.id.btnAddMedia);
        linearLayoutImages = findViewById(R.id.linearLayoutImages);
        tvLocation = findViewById(R.id.tvLocation);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvColor = findViewById(R.id.tvColor);

        // Initialize Firebase authentication and Firestore
        firebaseAuth = FirebaseAuth.getInstance();
        userID = firebaseAuth.getCurrentUser().getUid();
        fStore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference();

        // Get postId and Collection Name from the intent
        postId = getIntent().getStringExtra("postId");
        collectionName = getIntent().getStringExtra("collectionName");
        if (postId == null || collectionName == null) {
            Toast.makeText(this, "No post ID or collection name provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load the post details
        loadPostDetails(postId, collectionName);

        // Set onClick listeners for the buttons
        btnToManagePosts
                .setOnClickListener(view -> startActivity(new Intent(EditPostActivity.this, ManagePostActivity.class)));
        btnAddLocation.setOnClickListener(v -> openLocationPicker());
        btnAddTimeDate.setOnClickListener(v -> openDateTimePicker());
        btnChangeContactDetails.setOnClickListener(v -> changeContactDetails());
        btnSave.setOnClickListener(v -> savePostDetails());
        btnAddColors.setOnClickListener(v -> showColorSelectionMenu());
        btnAddMedia.setOnClickListener(v -> openGallery());

        // Fetch user contact details
        fetchUserContactDetails();
    }

    // Load post details from Firestore
    private void loadPostDetails(String postId, String collectionName) {
        FirebaseFirestore.getInstance().collection(collectionName).document(postId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Load text data
                        etTitle.setText(documentSnapshot.getString("title"));
                        etDescription.setText(documentSnapshot.getString("description"));
                        selectedLocation = documentSnapshot.getString("location");
                        tvLocation.setText("Location: " + selectedLocation);
                        selectedDateTime = documentSnapshot.getString("dateTime");
                        tvDateTime.setText("Date and Time: " + selectedDateTime);
                        selectedColor = documentSnapshot.getString("color");
                        tvColor.setText("Color: " + selectedColor);

                        // Retrieve media URLs
                        List<String> mediaUrls = (List<String>) documentSnapshot.get("media");
                        if (mediaUrls != null) {
                            imageURLs.clear();
                            imageURLs.addAll(mediaUrls);

                            // Initialize ImageAdapter
                            imageAdapter = new ImageAdapter(EditPostActivity.this, imageURLs);

                            // Clear existing views
                            linearLayoutImages.removeAllViews();

                            // Add views to LinearLayout
                            for (int i = 0; i < imageAdapter.getCount(); i++) {
                                View imageView = imageAdapter.getView(i, null, linearLayoutImages);
                                linearLayoutImages.addView(imageView);
                            }
                        }
                    } else {
                        Toast.makeText(EditPostActivity.this, "Post not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading post details", e);
                    Toast.makeText(EditPostActivity.this, "Failed to load post details", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    // Fetch user contact details from Firestore
    private void fetchUserContactDetails() {
        DocumentReference docRef = fStore.collection(collectionName).document(postId);
        docRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    contactDetails.put("email", document.getString("contactDetails.email"));
                    contactDetails.put("phone", document.getString("contactDetails.phone"));
                } else {
                    Toast.makeText(EditPostActivity.this, "No contact details found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Exception eObj = task.getException();
                String errorMsg = eObj != null ? eObj.getMessage() : "Unknown error occurred";
                Toast.makeText(EditPostActivity.this, "Failed to retrieve contact details: " + errorMsg,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Change user contact details
    private void changeContactDetails() {
        DocumentReference docRef = fStore.collection(collectionName).document(postId);
        docRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    String email = document.getString("contactDetails.email");
                    String phone = document.getString("contactDetails.phone");
                    showContactDetailsDialog(email, phone);
                } else {
                    Toast.makeText(EditPostActivity.this, "No contact details found.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Exception eObj = task.getException();
                String errorMsg = eObj != null ? eObj.getMessage() : "Unknown error occurred";
                Toast.makeText(EditPostActivity.this, "Failed to retrieve contact details: " + errorMsg,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Show a dialog to change contact details
    private void showContactDetailsDialog(String email, String phone) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Contact Details");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_contact_details_for_manage_posts, null);
        builder.setView(dialogView);

        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);

        etEmail.setText(email);
        etPhone.setText(phone);

        builder.setPositiveButton("Save", (dialog, id) -> {
            String newEmail = etEmail.getText().toString();
            String newPhone = etPhone.getText().toString();

            contactDetails.put("email", newEmail);
            contactDetails.put("phone", newPhone);

            DocumentReference docRef = fStore.collection(collectionName).document(postId);
            docRef.update("contactDetails.email", newEmail, "contactDetails.phone", newPhone)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(EditPostActivity.this, "Contact details updated successfully",
                                Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(EditPostActivity.this, "Failed to update contact details", Toast.LENGTH_SHORT)
                                .show();
                    });

            dialog.dismiss();
        });

        builder.setNegativeButton("Cancel", (dialog, id) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Open location picker activity
    private void openLocationPicker() {
        Intent intent = new Intent(this, MapsActivity.class);
        startActivityForResult(intent, REQUEST_CODE_LOCATION);
    }

    // Open date and time picker dialog
    private void openDateTimePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (timeView, hourOfDay, minute) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth, hourOfDay, minute);
                selectedDateTime = selectedCalendar.getTime().toString();
                tvDateTime.setText("Date and Time: " + selectedDateTime);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePickerDialog.show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    // Show color selection menu
    private void showColorSelectionMenu() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select a Color");
        String[] colors = { "Red", "Blue", "Green", "Yellow", "Black", "White", "Orange", "Purple", "Other" };
        builder.setItems(colors, (dialog, which) -> {
            selectedColor = colors[which];
            tvColor.setText("Color: " + selectedColor);
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Open gallery to select images
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, REQUEST_CODE_GALLERY);
    }

    // Save post details to Firestore
    private void savePostDetails() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Title is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(description)) {
            Toast.makeText(this, "Description is required", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentReference docRef = fStore.collection(collectionName).document(postId);
        docRef.update(
                "title", title,
                "description", description,
                "location", selectedLocation,
                "dateTime", selectedDateTime,
                "color", selectedColor,
                "media", imageURLs,
                "contactDetails.email", contactDetails.get("email"),
                "contactDetails.phone", contactDetails.get("phone"))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditPostActivity.this, "Post details updated successfully", Toast.LENGTH_SHORT)
                            .show();
                    startActivity(new Intent(EditPostActivity.this, ManagePostActivity.class));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating post details", e);
                    Toast.makeText(EditPostActivity.this, "Failed to update post details", Toast.LENGTH_SHORT).show();
                });
    }

    // Handle result from activities
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_LOCATION && resultCode == Activity.RESULT_OK && data != null) {
            double latitude = data.getDoubleExtra("latitude", 0.0);
            double longitude = data.getDoubleExtra("longitude", 0.0);
            selectedLocation = latitude + ", " + longitude;
            tvLocation.setText("Location: " + selectedLocation);
        } else if (requestCode == REQUEST_CODE_GALLERY && resultCode == Activity.RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    uploadImageToFirebase(imageUri);
                }
            } else if (data.getData() != null) {
                Uri imageUri = data.getData();
                uploadImageToFirebase(imageUri);
            }
        }
    }

    // Upload selected image to Firebase Storage and get the download URL
    private void uploadImageToFirebase(Uri imageUri) {
        StorageReference fileRef = storageReference.child("images/" + System.currentTimeMillis() + ".jpg");
        fileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> {
                            imageURLs.add(uri.toString());
                            if (imageAdapter == null) {
                                imageAdapter = new ImageAdapter(EditPostActivity.this, imageURLs);
                            }
                            imageAdapter.notifyDataSetChanged();

                            linearLayoutImages.removeAllViews();
                            for (int i = 0; i < imageAdapter.getCount(); i++) {
                                View imageView = imageAdapter.getView(i, null, linearLayoutImages);
                                linearLayoutImages.addView(imageView);
                            }

                            Toast.makeText(EditPostActivity.this, "Image uploaded successfully", Toast.LENGTH_SHORT)
                                    .show();
                        })
                        .addOnFailureListener(e -> Toast
                                .makeText(EditPostActivity.this, "Failed to get image URL", Toast.LENGTH_SHORT).show()))
                .addOnFailureListener(e -> Toast
                        .makeText(EditPostActivity.this, "Failed to upload image", Toast.LENGTH_SHORT).show());
    }

    // Adapter class for LinearLayout to display images
    public class ImageAdapter extends BaseAdapter {

        private final List<String> imageUrls;
        private final Activity context;

        public ImageAdapter(Activity context, List<String> imageUrls) {
            this.context = context;
            this.imageUrls = imageUrls;
        }

        @Override
        public int getCount() {
            return imageUrls.size();
        }

        @Override
        public Object getItem(int position) {
            return imageUrls.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = context.getLayoutInflater().inflate(R.layout.item_grid_image, null);
            }

            ImageView imageView = view.findViewById(R.id.imageView);
            String imageUrl = imageUrls.get(position);

            // Load image into ImageView using Picasso
            Picasso.get().load(imageUrl).into(imageView);

            // Set an OnClickListener for the image view to allow removal
            imageView.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setMessage("Do you want to remove this image?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            imageUrls.remove(position);
                            notifyDataSetChanged();
                            linearLayoutImages.removeAllViews();
                            for (int i = 0; i < getCount(); i++) {
                                View imgView = getView(i, null, linearLayoutImages);
                                linearLayoutImages.addView(imgView);
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            });

            return view;
        }
    }
}
