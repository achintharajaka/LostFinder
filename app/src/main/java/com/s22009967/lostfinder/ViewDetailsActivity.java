package com.s22009967.lostfinder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

public class ViewDetailsActivity extends AppCompatActivity {

    // UI elements
    TextView nid, fullName, gender, birthday, email, phone, location;
    Button editPswBtn, backToSettingsBtn, goToEdit;
    ImageView profilePic, notificationsBtn;

    // Firebase
    FirebaseAuth fAuth;
    FirebaseFirestore fStore;
    FirebaseUser user;
    StorageReference storageReference;
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_details);

        // Initialize UI elements
        notificationsBtn = findViewById(R.id.notifications);
        backToSettingsBtn = findViewById(R.id.back_to_settings);
        nid = findViewById(R.id.mNic2);
        fullName = findViewById(R.id.mFullName2);
        gender = findViewById(R.id.gender2);
        birthday = findViewById(R.id.birthday);
        email = findViewById(R.id.mEmail2);
        phone = findViewById(R.id.mPhone2);
        location = findViewById(R.id.location);
        profilePic = findViewById(R.id.profilePic);
        editPswBtn = findViewById(R.id.editPswBtn);
        goToEdit = findViewById(R.id.go_to_edit);

        // Initialize Firebase
        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference();
        user = fAuth.getCurrentUser();
        userId = user.getUid();

        // Load profile picture from Firebase Storage
        loadProfilePicture();

        // Load user details from Firestore
        loadUserDetails();

        // Handle password reset
        handlePasswordReset();

        // Handle notifications button click
        notificationsBtn.setOnClickListener(view -> startActivity(new Intent(ViewDetailsActivity.this, NotificationActivity.class)));

        // Handle go to edit button click
        goToEdit.setOnClickListener(view -> startActivity(new Intent(ViewDetailsActivity.this, EditDetailsActivity.class)));

        // Handle back to settings button click
        backToSettingsBtn.setOnClickListener(view -> startActivity(new Intent(ViewDetailsActivity.this, SettingsActivity.class)));
    }

    // Load profile picture from Firebase Storage
    private void loadProfilePicture() {
        StorageReference profileRef = storageReference.child("users/"+userId+"/profile.jpg");
        profileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
            @Override
            public void onSuccess(Uri uri) {
                Picasso.get().load(uri).into(profilePic);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(ViewDetailsActivity.this, "Profile Picture Receive Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Load user details from Firestore
    private void loadUserDetails() {
        DocumentReference documentReference = fStore.collection("users").document(userId);
        documentReference.addSnapshotListener(this, new EventListener<DocumentSnapshot>() {
            @Override
            public void onEvent(@Nullable DocumentSnapshot documentSnapshot, @Nullable FirebaseFirestoreException e) {
                if(documentSnapshot.exists()){
                    nid.setText(documentSnapshot.getString("nid"));
                    fullName.setText(documentSnapshot.getString("fName"));
                    gender.setText(documentSnapshot.getString("gender"));
                    birthday.setText(documentSnapshot.getString("birthday"));
                    email.setText(documentSnapshot.getString("email"));
                    phone.setText(documentSnapshot.getString("phone"));
                    location.setText(documentSnapshot.getString("location"));
                } else {
                    Log.d("tag","onEvent: Document do not exist");
                }
            }
        });
    }

    // Handle password reset
    private void handlePasswordReset() {
        editPswBtn.setOnClickListener((v) -> {
            final EditText resetPsw = new EditText(v.getContext());
            final AlertDialog.Builder passwordResetDialog = new AlertDialog.Builder(v.getContext());

            passwordResetDialog.setTitle("Reset Password ?");
            passwordResetDialog.setMessage("Enter New Password. Should be more than 6 characters.");
            passwordResetDialog.setView(resetPsw);

            passwordResetDialog.setPositiveButton("Yes", (dialog, which) -> {
                String newPwd = resetPsw.getText().toString();
                user.updatePassword(newPwd).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(ViewDetailsActivity.this, "Password Reset Successfully.", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(ViewDetailsActivity.this, "Password Reset Failed.", Toast.LENGTH_SHORT).show();
                    }
                });
            });
            passwordResetDialog.setNegativeButton("No", (dialog, which) -> {});
            passwordResetDialog.create().show();
        });
    }
}
