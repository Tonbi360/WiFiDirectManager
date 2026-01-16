package com.p2p.framework.identity;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages the "Outfit" - The cosmetic, human-readable identity.
 * This data is changeable and does not affect cryptographic trust.
 */
public class UserIdentity {
    private static final String PREFS_NAME = "user_identity_prefs";
    private static final String KEY_USERNAME = "display_name";
    private static final String DEFAULT_NAME = "Anonymous Peer";

    private final SharedPreferences prefs;

    public UserIdentity(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, DEFAULT_NAME);
    }

    public void setUsername(String newName) {
        if (newName != null && !newName.trim().isEmpty()) {
            prefs.edit().putString(KEY_USERNAME, newName.trim()).apply();
        }
    }

    /**
     * Resets the identity to default.
     */
    public void clear() {
        prefs.edit().clear().apply();
    }
}