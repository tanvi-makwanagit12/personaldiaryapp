package com.example.mypersonaldiary;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAddEntry;
    DiaryAdapter diaryAdapter;
    List<DiaryEntry> diaryList;
    DatabaseHelper db;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Views
        ImageButton btnProfile = findViewById(R.id.btnProfile);
        recyclerView = findViewById(R.id.recyclerView);
        fabAddEntry = findViewById(R.id.fabAdd);
        db = new DatabaseHelper(this);

        // ✅ Get logged-in userId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        userId = prefs.getInt("user_id", -1);

        // ✅ Load entries from database
        diaryList = new ArrayList<>();
        loadDiaryEntries();

        // ✅ Setup adapter
        diaryAdapter = new DiaryAdapter(diaryList, entry -> {
            Intent intent = new Intent(MainActivity.this, ViewEntryActivity.class);
            intent.putExtra("id", entry.getId());       // send id
            intent.putExtra("title", entry.getTitle());
            intent.putExtra("date", entry.getDate());
            intent.putExtra("time", entry.getTime());
            intent.putExtra("mood", entry.getMood());
            intent.putExtra("content", entry.getContent());
          //  intent.putExtra("imagePath", entry.getImagePath());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(diaryAdapter);

        // ✅ FAB → open AddEntryActivity
        fabAddEntry.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEntryActivity.class);
            startActivity(intent);
        });

        // ✅ Profile button → open ProfileActivity
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });
    }

    // ---------------------------
    // Load diary entries from DB
    // ---------------------------
    private void loadDiaryEntries() {
        Cursor cursor = db.getAllDiaryEntries(userId);
        if (cursor != null) {
            Log.d("MainActivity", "Entries count: " + cursor.getCount()); // ✅ Debug log
            if (cursor.getCount() == 0) {
                Log.d("MainActivity", "No diary entries found for userId=" + userId);
            }
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                    String time = cursor.getString(cursor.getColumnIndexOrThrow("time"));
                    String mood = cursor.getString(cursor.getColumnIndexOrThrow("mood"));
                    String content = cursor.getString(cursor.getColumnIndexOrThrow("content"));
                  //  String image = cursor.getString(cursor.getColumnIndexOrThrow("imagePath")); // ✅ FIXED
                    String image = "test";
                    diaryList.add(new DiaryEntry(id, title, date, time, mood, content, image));
                } while (cursor.moveToNext());
            }
            cursor.close();
        } else {
            Log.e("MainActivity", "Cursor is null - check DB query");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list whenever returning to MainActivity
        diaryList.clear();
        loadDiaryEntries();
        diaryAdapter.notifyDataSetChanged();
    }
}
