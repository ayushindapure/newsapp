package com.example.newsapp.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "videos")
public class Video {

    @PrimaryKey(autoGenerate = true)
    public int id;

    // Foreign key — which user owns this video
    @ColumnInfo(name = "user_id")
    public int userId;

    @ColumnInfo(name = "url")
    public String url;

    public Video(int userId, String url) {
        this.userId = userId;
        this.url    = url;
    }
}