package com.example.luxevistaresort;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputEditText editTextEditFullName;
    private TextInputEditText editTextEditEmail;
    private Button buttonSaveProfile;
    private DatabaseHelper databaseHelper;
    private String currentEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        toolbar = findViewById(R.id.toolbarEditProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextEditFullName = findViewById(R.id.editTextEditFullName);
        editTextEditEmail = findViewById(R.id.editTextEditEmail);
        buttonSaveProfile = findViewById(R.id.buttonSaveProfile);

        databaseHelper = new DatabaseHelper(this);

        // **Retrieve the logged-in user's email from MainActivity**
        currentEmail = MainActivity.loggedInUserEmail;

        if (currentEmail != null && !currentEmail.isEmpty()) {
            User user = databaseHelper.getUser(currentEmail);
            if (user != null) {
                editTextEditFullName.setText(user.getFullName());
                editTextEditEmail.setText(user.getEmail());
            } else {
                Toast.makeText(this, "Error loading profile data for editing.", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
        }

        buttonSaveProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newFullName = editTextEditFullName.getText().toString().trim();
                String newEmail = editTextEditEmail.getText().toString().trim();

                if (newFullName.isEmpty() || newEmail.isEmpty()) {
                    Toast.makeText(EditProfileActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }


                boolean updated = databaseHelper.updateUser(currentEmail, newFullName, newEmail);

                if (updated) {
                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

                    MainActivity.loggedInUserEmail = newEmail;
                    finish();
                } else {
                    Toast.makeText(EditProfileActivity.this, "Profile update failed", Toast.LENGTH_SHORT).show();
                }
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
}