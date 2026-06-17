package com.example.mypersonaldiary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEntryActivity extends AppCompatActivity {

    EditText etTitle, etContent, etMood;
    TextView tvDate;
    Button btnSave, btnPickImage;
    ImageView ivPreview;
    DatabaseHelper dbHelper;

    String selectedImagePath = null;
    static final int PICK_IMAGE = 100;

    int userId; // logged-in user id (passed from Login/MainActivity)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_entry);

        etTitle = findViewById(R.id.etEntryTitle);
        etContent = findViewById(R.id.etEntryContent);
        etMood = findViewById(R.id.etEntryMood);
        tvDate = findViewById(R.id.tvEntryDate);
        btnSave = findViewById(R.id.btnSaveEntry);
        btnPickImage = findViewById(R.id.btnPickImage);
        ivPreview = findViewById(R.id.ivPreview);
        dbHelper = new DatabaseHelper(this);

        // ✅ Get userId from intent (set in LoginActivity → MainActivity → AddEntryActivity)
//        userId = getIntent().getIntExtra("user_id", -1);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        // Set current date & time
        String currentDateTime = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        tvDate.setText("Date: " + currentDateTime);

        // Pick image from gallery
        btnPickImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_IMAGE);
        });

        // Save entry
        btnSave.setOnClickListener(v -> {

            Toast.makeText(AddEntryActivity.this, "user id=" + userId, Toast.LENGTH_SHORT).show();

            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();
            String mood = etMood.getText().toString().trim();

            // Split date & time
            String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
            String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(AddEntryActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                // ✅ Use DatabaseHelper method
                Toast.makeText(AddEntryActivity.this, "user id" + userId, Toast.LENGTH_SHORT).show();

                boolean result = dbHelper.addDiaryEntry(title, content, date, time, mood, selectedImagePath, userId);

                if (result) {
                    Toast.makeText(AddEntryActivity.this, "Entry added", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddEntryActivity.this, "Error adding entry", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                selectedImagePath = imageUri.toString(); // ✅ store URI string
                ivPreview.setImageURI(imageUri);
                ivPreview.setVisibility(View.VISIBLE);
            }
        }
    }
}
