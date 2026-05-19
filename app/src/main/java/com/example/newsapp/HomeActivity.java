package com.example.newsapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.newsapp.db.AppDatabase;
import com.example.newsapp.model.Video;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeActivity extends AppCompatActivity {

    private WebView  webviewPlayer;
    private EditText etUrl;
    private TextView tvError;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        session = new SessionManager(this);

        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (webviewPlayer.canGoBack()) {
                            webviewPlayer.goBack();
                        } else {
                            setEnabled(false);
                            getOnBackPressedDispatcher().onBackPressed();
                        }
                    }
                });

        // Guard: should not reach here without a session
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ── Bind views ───────────────────────────────────────────────────
        webviewPlayer = findViewById(R.id.webview_player);
        etUrl         = findViewById(R.id.et_url);
        tvError       = findViewById(R.id.tv_error);
        TextView tvWelcome = findViewById(R.id.tv_welcome);

        tvWelcome.setText("Hi, " + session.getFullName().split(" ")[0]);

        // ── WebView setup ────────────────────────────────────────────────
        WebSettings settings = webviewPlayer.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setDomStorageEnabled(true);
        webviewPlayer.setWebChromeClient(new WebChromeClient());
        webviewPlayer.setWebViewClient(new WebViewClient());

        // ── Play button ──────────────────────────────────────────────────
        Button btnPlay = findViewById(R.id.btn_play);
        btnPlay.setOnClickListener(v -> playVideo(etUrl.getText().toString().trim()));

        // ── Add to Playlist ──────────────────────────────────────────────
        Button btnAdd = findViewById(R.id.btn_add_playlist);
        btnAdd.setOnClickListener(v -> addToPlaylist(etUrl.getText().toString().trim()));

        // ── My Playlist ──────────────────────────────────────────────────
        Button btnPlaylist = findViewById(R.id.btn_my_playlist);
        btnPlaylist.setOnClickListener(v ->
                startActivity(new Intent(this, PlaylistActivity.class)));

        // ── Logout ───────────────────────────────────────────────────────
        Button btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> logout());
    }

    /** Called from PlaylistActivity when user taps a saved URL. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String url = intent.getStringExtra("play_url");
        if (url != null) {
            etUrl.setText(url);
            playVideo(url);
        }
    }

    private void playVideo(String url) {
        hideError();
        if (!YoutubeUtils.isValidYoutubeUrl(url)) {
            showError("Invalid YouTube URL. Please paste a valid link.");
            return;
        }
        String videoId = YoutubeUtils.extractVideoId(url);
        String html    = YoutubeUtils.buildEmbedHtml(videoId);
        webviewPlayer.loadDataWithBaseURL(
                "https://www.youtube.com", html, "text/html", "utf-8", null);
    }

    private void addToPlaylist(String url) {
        hideError();
        if (!YoutubeUtils.isValidYoutubeUrl(url)) {
            showError("Invalid YouTube URL. Cannot add to playlist.");
            return;
        }
        int userId = session.getUserId();
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            // Prevent duplicates
            Video existing = db.videoDao().findByUserAndUrl(userId, url);
            runOnUiThread(() -> {
                if (existing != null) {
                    Toast.makeText(this,
                            "Already in your playlist!", Toast.LENGTH_SHORT).show();
                } else {
                    executor.execute(() -> {
                        db.videoDao().insert(new Video(userId, url));
                        runOnUiThread(() ->
                                Toast.makeText(this,
                                        "Added to playlist ✓", Toast.LENGTH_SHORT).show());
                    });
                }
            });
        });
    }

    private void logout() {
        session.clearSession();
        webviewPlayer.loadUrl("about:blank");
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
        tvError.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}