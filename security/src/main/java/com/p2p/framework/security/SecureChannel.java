package com.p2p.framework.security;

import android.util.Log;

/**
 * Layer 3: The Wrapper.
 * This represents a single secure session with a peer.
 * It manages the session key and provides a high-level wrap/unwrap API.
 */
public class SecureChannel {
    private static final String TAG = "SecureChannel";
    
    private final CryptoEngine engine;
    private byte[] sessionKey;

    public SecureChannel(byte[] sessionKey) {
        this.engine = new CryptoEngine();
        this.sessionKey = sessionKey;
    }

    /**
     * Takes plain bytes and returns an encrypted, authenticated payload.
     */
    public byte[] wrap(byte[] plainData) {
        if (sessionKey == null) return null;
        try {
            return engine.encrypt(plainData, sessionKey);
        } catch (Exception e) {
            Log.e(TAG, "Encryption failed: " + e.getMessage());
            return null;
        }
    }

    /**
     * Takes encrypted bytes and returns the original plain data.
     * Throws an error (returns null) if the data has been tampered with.
     */
    public byte[] unwrap(byte[] encryptedData) {
        if (sessionKey == null) return null;
        try {
            return engine.decrypt(encryptedData, sessionKey);
        } catch (Exception e) {
            Log.e(TAG, "Decryption failed (Tampering detected?): " + e.getMessage());
            return null;
        }
    }

    public void close() {
        // Zero out the key in memory for extra security
        if (sessionKey != null) {
            for (int i = 0; i < sessionKey.length; i++) sessionKey[i] = 0;
        }
        sessionKey = null;
    }
}