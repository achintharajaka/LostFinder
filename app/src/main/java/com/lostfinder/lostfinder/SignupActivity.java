package com.lostfinder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    // Tag for logging messages
    public static final String TAG = "TAG";

    // EditText fields for user input
    EditText mEmail;
    EditText mPhone;
    EditText mFullName;
    EditText mNic;
    EditText mPassword;
    EditText mRePassword;

    // Button for sign-up action
    Button signUpBtn;

    // Firebase Authentication instance
    FirebaseAuth fAuth;

    // Progress bar to indicate loading state
    ProgressBar mProgressBar;

    // ImageView for password visibility toggle
    ImageView mEyeLogo1;
    ImageView mEyeLogo2;

    // Firebase Firestore instance
    FirebaseFirestore fStore;

    // String to store user ID
    String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Initialize UI elements
        Button loginBtn = findViewById(R.id.loginpButton2);
        mEmail = findViewById(R.id.mEmail);
        mPhone = findViewById(R.id.mPhone);
        mFullName = findViewById(R.id.mFullName);
        mNic = findViewById(R.id.mNic);
        mPassword = findViewById(R.id.mPassword);
        mRePassword = findViewById(R.id.mRePassword);
        signUpBtn = findViewById(R.id.signUpButton2);
        mEyeLogo1 = findViewById(R.id.eyelogo1);
        mEyeLogo2 = findViewById(R.id.eyelogo2);
        mProgressBar = findViewById(R.id.mProgressBar);

        // Initialize Firebase Auth and Firestore
        fAuth = FirebaseAuth.getInstance();
        fStore = FirebaseFirestore.getInstance();

        // Navigate to login activity
        loginBtn.setOnClickListener(view -> startActivity(new Intent(SignupActivity.this, LoginActivity.class)));

        // Set click listeners for eye logos to toggle password visibility
        mEyeLogo1.setOnClickListener(v -> togglePasswordVisibility(mPassword));
        mEyeLogo2.setOnClickListener(v -> togglePasswordVisibility(mRePassword));

        // Handle sign up button click
        signUpBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get user input
                String email = mEmail.getText().toString().trim();
                String phone = mPhone.getText().toString().trim();
                String fullName = mFullName.getText().toString().trim();
                String nID = mNic.getText().toString().trim();
                String password = mPassword.getText().toString().trim();
                String rePassword = mRePassword.getText().toString().trim();

                // Validate user input
                if (TextUtils.isEmpty(email)) {
                    mEmail.setError("Email is Required");
                    return;
                }

                if (TextUtils.isEmpty(phone)) {
                    mPhone.setError("Phone Number is Required");
                    return;
                }

                try {
                    long phoneNumber = Long.parseLong(phone);
                    if (String.valueOf(phoneNumber).length() != 9) {
                        mPhone.setError("Phone Number must have 9 digits");
                        return;
                    }
                } catch (NumberFormatException e) {
                    Log.e(TAG, "Invalid phone number format", e);
                    mPhone.setError("Invalid Phone Number");
                    return;
                }

                if (TextUtils.isEmpty(fullName)) {
                    mFullName.setError("Full Name is Required");
                    return;
                }

                if (nID.length() != 12 && (nID.length() != 10 || !nID.matches("\\d{9}[Vv]"))) {
                    mNic.setError("ID Number must have 12 digits or 10 digits (9 digits followed by 'V' or 'v')");
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    mPassword.setError("Password is Required");
                    return;
                }

                if (password.length() < 6) {
                    mPassword.setError("Password must be six characters or more");
                    return;
                }

                if (!password.equals(rePassword)) {
                    mRePassword.setError("Passwords do not match");
                    return;
                }

                // Show progress bar
                mProgressBar.setVisibility(View.VISIBLE);

                // Create user with email and password
                fAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Send verification email
                                    FirebaseUser verifyUser = fAuth.getCurrentUser();
                                    verifyUser.sendEmailVerification()
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    Toast.makeText(SignupActivity.this,
                                                            "Verification email has been sent. Please check your inbox and spam.",
                                                            Toast.LENGTH_SHORT).show();
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Log.d(TAG, "onFailure: Email not sent" + e.getMessage());
                                                }
                                            });

                                    // Show success message
                                    Toast.makeText(SignupActivity.this,
                                            "Signup Successful. Click help icon on status bar to view app guide video",
                                            Toast.LENGTH_SHORT).show();

                                    // Get user ID and create user profile in Firestore
                                    userID = fAuth.getCurrentUser().getUid();
                                    DocumentReference documentReference = fStore.collection("users").document(userID);
                                    Map<String, Object> user = new HashMap<>();
                                    user.put("fName", fullName);
                                    user.put("email", email);
                                    user.put("phone", phone);
                                    user.put("nid", nID);
                                    documentReference.set(user).addOnSuccessListener(new OnSuccessListener<Void>() {
                                        @Override
                                        public void onSuccess(Void aVoid) {
                                            Log.d(TAG, "onSuccess: User profile is created for " + userID);
                                        }
                                    }).addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Log.d(TAG, "onFailure: " + e.toString());
                                        }
                                    });

                                    // Navigate to main activity
                                    startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                                } else {
                                    // Show failure message
                                    Toast.makeText(SignupActivity.this,
                                            "Please Retry: " + task.getException().getMessage(), Toast.LENGTH_SHORT)
                                            .show();
                                    mProgressBar.setVisibility(View.GONE);
                                }
                            }
                        });
            }
        });
    }

    // Toggle password visibility
    private void togglePasswordVisibility(EditText editText) {
        // Check if password is currently visible
        boolean isPasswordVisible = editText
                .getTransformationMethod() instanceof android.text.method.HideReturnsTransformationMethod;

        // Toggle password visibility
        if (isPasswordVisible) {
            // If password is visible, hide it
            editText.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
            editText.setSelection(editText.getText().length()); // Maintain cursor position
        } else {
            // If password is hidden, show it
            editText.setTransformationMethod(android.text.method.HideReturnsTransformationMethod.getInstance());
            editText.setSelection(editText.getText().length()); // Maintain cursor position
        }
    }
}
