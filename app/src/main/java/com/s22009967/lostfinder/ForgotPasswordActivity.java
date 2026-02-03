package com.s22009967.lostfinder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    // Declare UI elements
    private EditText recoverMail;
    private ProgressBar mProgressBar;
    private FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Initialize UI elements
        recoverMail = findViewById(R.id.recoveryMail);
        mProgressBar = findViewById(R.id.mProgressBar);
        fAuth = FirebaseAuth.getInstance();

        Button loginBtn = findViewById(R.id.loginpButton3);
        Button recoveryBtn = findViewById(R.id.recoveryButton);

        // Set up onClick listener for login button to navigate to MainActivity
        loginBtn.setOnClickListener(view -> startActivity(new Intent(ForgotPasswordActivity.this, LoginActivity.class)));

        // Set up onClick listener for recovery button to send password reset email
        recoveryBtn.setOnClickListener(view -> {
            String email = recoverMail.getText().toString().trim();

            // Check if the email field is empty
            if (TextUtils.isEmpty(email)) {
                recoverMail.setError("Email is Required");
                return;
            }

            // Show progress bar while processing the password reset request
            mProgressBar.setVisibility(View.VISIBLE);

            // Send password reset email
            fAuth.sendPasswordResetEmail(email).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    // Notify user of success
                    Toast.makeText(ForgotPasswordActivity.this, "Reset link sent to your email", Toast.LENGTH_SHORT).show();
                    mProgressBar.setVisibility(View.GONE);

                    // Navigate to MainActivity
                    startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                    finish();
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    // Notify user of failure
                    Toast.makeText(ForgotPasswordActivity.this, "Failed to send reset link. Please try again", Toast.LENGTH_SHORT).show();
                    mProgressBar.setVisibility(View.GONE);
                }
            });
        });
    }
}
