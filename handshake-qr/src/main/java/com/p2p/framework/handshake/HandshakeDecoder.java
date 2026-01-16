package com.p2p.framework.handshake;

import android.util.Log;

/**
 * Parses a raw string into a HandshakeData object.
 * Logic: Validates format, checks version, and extracts fields.
 */
public class HandshakeDecoder {
    private static final String TAG = "HandshakeDecoder";
    private static final String PREFIX = "P2P:";

    public HandshakeData decode(String raw) {
        if (raw == null || !raw.startsWith(PREFIX)) {
            Log.e(TAG, "Invalid format: Missing P2P prefix");
            return null;
        }

        try {
            // Remove prefix "P2P:"
            String dataPart = raw.substring(PREFIX.length());
            
            // Split by the pipe character
            // Note: split takes a regex, so we escape the pipe
            String[] parts = dataPart.split("\\|");

            if (parts.length < 4) {
                Log.e(TAG, "Invalid format: Insufficient data parts");
                return null;
            }

            // 1. Version
            int version = Integer.parseInt(parts[0]);
            
            // 2. Device Name
            String name = parts[1];
            
            // 3. Device Address (MAC)
            String address = parts[2];
            
            // 4. Security Key
            String key = parts[3];

            // Validation: Ensure MAC address looks somewhat valid
            if (address.isEmpty() || !address.contains(":")) {
                Log.e(TAG, "Invalid format: Malformed MAC address");
                // We still return it, but log the warning
            }

            return new HandshakeData(version, name, address, key);

        } catch (Exception e) {
            Log.e(TAG, "Decoding failed: " + e.getMessage());
            return null;
        }
    }
}