package com.example.newsapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.newsapp.db.AppDatabase;
import com.example.newsapp.model.Video;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PlaylistActivity extends AppCompatActivity {

    private PlaylistAdapter adapter;
    private TextView tvEmpty;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playlist);

        SessionManager session = new SessionManager(this);

        // Guard
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvEmpty = findViewById(R.id.tv_empty);
        RecyclerView rv = findViewById(R.id.rv_playlist);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // ── Back ─────────────────────────────────────────────────────────
        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        // ── Logout ───────────────────────────────────────────────────────
        Button btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // ── Load videos for this user ────────────────────────────────────
        int userId = session.getUserId();
        executor.execute(() -> {
            List<Video> videos = AppDatabase.getInstance(this)
                    .videoDao()
                    .getVideosForUser(userId);

            runOnUiThread(() -> {
                if (videos.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rv.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    rv.setVisibility(View.VISIBLE);

                    adapter = new PlaylistAdapter(
                            videos,
                            video -> playOnHome(video.url),   // tap → play on Home
                            (video, pos) -> deleteVideo(video, pos) // ✕ → delete
                    );
                    rv.setAdapter(adapter);
                }
            });
        });
    }

    /** Send the URL back to HomeActivity to play. */
    private void playOnHome(String url) {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("play_url", url);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void deleteVideo(Video video, int position) {
        executor.execute(() -> {
            AppDatabase.getInstance(this).videoDao().delete(video);
            runOnUiThread(() -> {
                adapter.removeAt(position);
                // Show empty state if last item removed
                if (adapter.getItemCount() == 0) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    findViewById(R.id.rv_playlist).setVisibility(View.GONE);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}