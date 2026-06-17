package com.example.mypersonaldiary;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditEntryActivity extends AppCompatActivity {

    EditText etEditTitle, etEditContent, etEditMood;
    ImageView ivEditImage;
    Button btnSaveChanges, btnCancelEdit;
    DatabaseHelper dbHelper;

    int entryId;
    String imagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_entry);

        // Initialize
        etEditTitle = findViewById(R.id.etEditTitle);
        etEditContent = findViewById(R.id.etEditContent);
        etEditMood = findViewById(R.id.etEditMood);
        ivEditImage = findViewById(R.id.ivEditImage);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        dbHelper = new DatabaseHelper(this);

        // Get data from Intent
        entryId = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String content = getIntent().getStringExtra("content");
        String mood = getIntent().getStringExtra("mood");
        imagePath = getIntent().getStringExtra("imagePath");

        // Pre-fill fields
        etEditTitle.setText(title);
        etEditContent.setText(content);
        etEditMood.setText(mood);

        if (imagePath != null && !imagePath.isEmpty()) {
            ivEditImage.setImageBitmap(BitmapFactory.decodeFile(imagePath));
        }

        // --- Save Changes ---
        btnSaveChanges.setOnClickListener(v -> {
            String newTitle = etEditTitle.getText().toString().trim();
            String newContent = etEditContent.getText().toString().trim();
            String newMood = etEditMood.getText().toString().trim();

            if (newTitle.isEmpty() || newContent.isEmpty()) {
                Toast.makeText(this, "Title and Content cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", newTitle);
            values.put("content", newContent);
            values.put("mood", newMood);
            values.put("imagePath", imagePath);

            int rows = db.update("diary", values, "id=?", new String[]{String.valueOf(entryId)});
            if (rows > 0) {
                Toast.makeText(this, "Entry updated", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EditEntryActivity.this, ViewEntryActivity.class);
                intent.putExtra("id", entryId);
                intent.putExtra("title", newTitle);
                intent.putExtra("content", newContent);
                intent.putExtra("mood", newMood);
                intent.putExtra("imagePath", imagePath);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        });

        // --- Cancel Edit ---
        btnCancelEdit.setOnClickListener(v -> finish());
    }
}
