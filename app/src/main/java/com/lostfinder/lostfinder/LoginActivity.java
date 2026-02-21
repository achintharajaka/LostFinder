package com.lostfinder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    // UI elements
    EditText mEmail, mPassword;
    Button signUpBtn, logInBtn;
    TextView forgotPw;
    ProgressBar mProgressBar;
    ConstraintLayout x;

    // Firebase authentication instance
    FirebaseAuth fAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize UI elements
        mEmail = findViewById(R.id.mEmail);
        mPassword = findViewById(R.id.mPassword);
        logInBtn = findViewById(R.id.logInBtn);
        signUpBtn = findViewById(R.id.signUpBtn1);
        forgotPw = findViewById(R.id.forgotpw_txt);
        mProgressBar = findViewById(R.id.mProgressBar2);

        // Initialize Firebase authentication instance
        fAuth = FirebaseAuth.getInstance();

        // Check if the user is already signed in
        if (fAuth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish(); // Finish MainActivity to prevent going back to it on pressing back button
        }

        // Click listener for sign up button to navigate to sign up activity
        signUpBtn.setOnClickListener(view -> startActivity(new Intent(LoginActivity.this, SignupActivity.class)));

        // Click listener for forgot password text to navigate to forgot password
        // activity
        forgotPw.setOnClickListener(
                view -> startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class)));

        // Click listener for login button
        logInBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });
    }

    // User login
    private void loginUser() {
        // Get email and password from EditText fields
        String email = mEmail.getText().toString().trim();
        String password = mPassword.getText().toString().trim();

        // Validate email and password
        if (TextUtils.isEmpty(email)) {
            mEmail.setError("Email is Required");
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

        // Display progress bar
        mProgressBar.setVisibility(View.VISIBLE);

        // Sign in with email and password using Firebase authentication
        fAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                // Hide progress bar after task completion
                mProgressBar.setVisibility(View.GONE);

                if (task.isSuccessful()) {
                    // Check if the user's email is verified
                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                    if (user != null && user.isEmailVerified()) {
                        // If login successful and email is verified, show success message and navigate
                        // to dashboard activity
                        Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(getApplicationContext(), DashboardActivity.class));
                        finish(); // Finish MainActivity to prevent going back to it on pressing back button
                    } else {
                        // If email is not verified, prompt the user to verify their email
                        Toast.makeText(LoginActivity.this, "Please verify your email before logging in.",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // If login unsuccessful, show error message
                    Toast.makeText(LoginActivity.this, "Entered Details Incorrect: " + task.getException().getMessage(),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

}
