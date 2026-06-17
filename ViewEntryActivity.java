package com.example.mypersonaldiary;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ViewEntryActivity extends AppCompatActivity {

    TextView tvEntryTitle, tvEntryDate, tvEntryTime, tvEntryMood, tvEntryContent;
    ImageView ivEntryImage;
    Button btnEditEntry, btnDeleteEntry;

    DatabaseHelper dbHelper;
    int entryId; // primary key for this diary entry

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_entry);

        // Initialize
        tvEntryTitle = findViewById(R.id.tvEntryTitle);
        tvEntryDate = findViewById(R.id.tvEntryDate);
        tvEntryTime = findViewById(R.id.tvEntryTime);
        tvEntryMood = findViewById(R.id.tvEntryMood);
        tvEntryContent = findViewById(R.id.tvEntryContent);
        ivEntryImage = findViewById(R.id.ivEntryImage);
        btnEditEntry = findViewById(R.id.btnEditEntry);
        btnDeleteEntry = findViewById(R.id.btnDeleteEntry);
        dbHelper = new DatabaseHelper(this);

        // Receive data from Intent (sent from MainActivity/DiaryAdapter)
        entryId = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String date = getIntent().getStringExtra("date");
        String time = getIntent().getStringExtra("time");
        String mood = getIntent().getStringExtra("mood");
        String content = getIntent().getStringExtra("content");
        String imagePath = getIntent().getStringExtra("imagePath");

        // Populate UI
        tvEntryTitle.setText(title);
        tvEntryDate.setText("Date: " + date);
        tvEntryTime.setText("Time: " + time);
        tvEntryMood.setText("Mood: " + mood);
        tvEntryContent.setText(content);

        if (imagePath != null && !imagePath.isEmpty()) {
            ivEntryImage.setImageBitmap(BitmapFactory.decodeFile(imagePath));
        } else {
            ivEntryImage.setImageResource(android.R.color.transparent);
        }

        // --- Edit Button ---
        btnEditEntry.setOnClickListener(v -> {
            Intent intent = new Intent(ViewEntryActivity.this, EditEntryActivity.class);
            intent.putExtra("id", entryId);
            intent.putExtra("title", title);
            intent.putExtra("content", content);
            intent.putExtra("mood", mood);
            intent.putExtra("imagePath", imagePath);
            startActivity(intent);
        });


        // --- Delete Button ---
        btnDeleteEntry.setOnClickListener(v -> {
            new AlertDialog.Builder(ViewEntryActivity.this)
                    .setTitle("Delete Entry")
                    .setMessage("Are you sure you want to delete this entry?")
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            SQLiteDatabase db = dbHelper.getWritableDatabase();
                            int result = db.delete("diary", "id=?", new String[]{String.valueOf(entryId)});
                            if (result > 0) {
                                Toast.makeText(ViewEntryActivity.this, "Entry deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(ViewEntryActivity.this, "Error deleting entry", Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }
}
