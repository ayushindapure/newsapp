package com.example.newsapp;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles all YouTube URL formats:
 *  - https://www.youtube.com/watch?v=VIDEO_ID
 *  - https://youtu.be/VIDEO_ID
 *  - https://www.youtube.com/embed/VIDEO_ID
 *  - https://youtube.com/shorts/VIDEO_ID
 */
public class YoutubeUtils {

    private static final Pattern YT_PATTERN = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})"
    );

    /**
     * Extracts the 11-character video ID from a YouTube URL.
     * Returns null if the URL is not a valid YouTube link.
     */
    public static String extractVideoId(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        Matcher m = YT_PATTERN.matcher(url);
        return m.find() ? m.group(1) : null;
    }

    /**
     * Builds an HTML page that embeds the YouTube iFrame player for the given video ID.
     * autoplay=1 starts playing immediately when loaded.
     */
    public static String buildEmbedHtml(String videoId) {
        return "<!DOCTYPE html><html><head>"
                + "<style>body{margin:0;background:#000;}"
                + "iframe{width:100%;height:100%;border:none;}</style>"
                + "</head><body>"
                + "<iframe src=\"https://www.youtube.com/embed/" + videoId
                + "?autoplay=1&playsinline=1\" "
                + "allow=\"autoplay; encrypted-media\" allowfullscreen></iframe>"
                + "</body></html>";
    }

    /** Returns true if the URL at least looks like a YouTube link. */
    public static boolean isValidYoutubeUrl(String url) {
        return extractVideoId(url) != null;
    }
}