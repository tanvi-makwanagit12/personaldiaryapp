package com.example.mypersonaldiary;

public class DiaryEntry {
    private int id;
    private String title, date, time, mood, content, imagePath;

    // Constructor without ID (for inserting new entries)
    public DiaryEntry(String title, String date, String time, String mood, String content, String imagePath) {
        this.title = title;
        this.date = date;
        this.time = time;
        this.mood = mood;
        this.content = content;
        this.imagePath = imagePath;
    }

    // Constructor with ID (for fetching existing entries from DB)
    public DiaryEntry(int id, String title, String date, String time, String mood, String content, String imagePath) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.time = time;
        this.mood = mood;
        this.content = content;
        this.imagePath = imagePath;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getMood() { return mood; }
    public String getContent() { return content; }
    public String getImagePath() { return imagePath; }

    // Setters (optional)
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDate(String date) { this.date = date; }
    public void setTime(String time) { this.time = time; }
    public void setMood(String mood) { this.mood = mood; }
    public void setContent(String content) { this.content = content; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}
