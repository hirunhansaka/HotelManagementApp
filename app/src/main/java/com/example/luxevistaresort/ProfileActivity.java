package com.example.luxevistaresort;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {

    private TextView textViewProfileFullName;
    private TextView textViewProfileEmail;
    private Toolbar toolbar;
    private Button buttonEditProfile;
    private DatabaseHelper databaseHelper;
    private String currentEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        textViewProfileFullName = findViewById(R.id.textViewProfileFullName);
        textViewProfileEmail = findViewById(R.id.textViewProfileEmail);
        buttonEditProfile = findViewById(R.id.buttonEditProfile);

        databaseHelper = new DatabaseHelper(this);

        // **Retrieve the logged-in user's email from the static variable in MainActivity**
        currentEmail = MainActivity.loggedInUserEmail;

        if (currentEmail != null && !currentEmail.isEmpty()) {
            User user = databaseHelper.getUser(currentEmail);
            if (user != null) {
                textViewProfileFullName.setText(user.getFullName());
                textViewProfileEmail.setText(user.getEmail());
            } else {
                textViewProfileFullName.setText("No name found");
                textViewProfileEmail.setText("No email found");
                Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
            }
        } else {
            textViewProfileFullName.setText("Not logged in");
            textViewProfileEmail.setText("Not logged in");
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            // Optionally redirect to the login screen if no email is found
        }

        buttonEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh user data using the static loggedInUserEmail
        currentEmail = MainActivity.loggedInUserEmail;
        if (currentEmail != null && !currentEmail.isEmpty()) {
            User user = databaseHelper.getUser(currentEmail);
            if (user != null) {
                textViewProfileFullName.setText(user.getFullName());
                textViewProfileEmail.setText(user.getEmail());
            }
        }
    }
}