package com.example.newsapp.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Delete;
import androidx.room.Query;
import com.example.newsapp.model.Video;
import java.util.List;

@Dao
public interface VideoDao {

    @Insert
    void insert(Video video);

    @Delete
    void delete(Video video);

    // Only returns videos belonging to the logged-in user
    @Query("SELECT * FROM videos WHERE user_id = :userId ORDER BY id DESC")
    List<Video> getVideosForUser(int userId);

    // Prevent saving duplicate URLs for the same user
    @Query("SELECT * FROM videos WHERE user_id = :userId AND url = :url LIMIT 1")
    Video findByUserAndUrl(int userId, String url);
}