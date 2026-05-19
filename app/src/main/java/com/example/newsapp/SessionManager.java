package com.example.newsapp;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the logged-in user's id and name in SharedPreferences
 * so every Activity can access it without passing Intents everywhere.
 */
public class SessionManager {

    private static final String PREF_NAME  = "istream_session";
    private static final String KEY_ID     = "user_id";
    private static final String KEY_NAME   = "full_name";
    private static final String KEY_UNAME  = "username";
    private static final int    NO_USER    = -1;

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(int userId, String fullName, String username) {
        prefs.edit()
                .putInt(KEY_ID, userId)
                .putString(KEY_NAME, fullName)
                .putString(KEY_UNAME, username)
                .apply();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn()    { return getUserId() != NO_USER; }
    public int    getUserId()      { return prefs.getInt(KEY_ID, NO_USER); }
    public String getFullName()    { return prefs.getString(KEY_NAME, ""); }
    public String getUsername()    { return prefs.getString(KEY_UNAME, ""); }
}