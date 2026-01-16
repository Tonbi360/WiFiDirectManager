package com.p2p.framework.handshake;

import android.util.Log;

/**
 * Converts HandshakeData into a compact string for QR generation.
 * Format: P2P:[version]|[name]|[mac_address]|[security_key]
 */
public class HandshakeEncoder {
    private static final String TAG = "HandshakeEncoder";
    private static final String PREFIX = "P2P:";
    private static final String DELIMITER = "\\|"; // Escaped for regex, used as |

    public String encode(HandshakeData data) {
        if (data == null) return "";

        StringBuilder builder = new StringBuilder();
        
        // 1. Add Version Header
        builder.append(PREFIX).append(data.getVersion());
        builder.append("|");

        // 2. Add Device Name (Sanitized)
        builder.append(sanitize(data.getDeviceName()));
        builder.append("|");

        // 3. Add MAC Address
        builder.append(sanitize(data.getDeviceAddress()));
        builder.append("|");

        // 4. Add Security Key
        builder.append(sanitize(data.getSecurityKey()));

        String result = builder.toString();
        Log.d(TAG, "Encoded payload: " + result);
        return result;
    }

    /**
     * Prevents the delimiter from appearing inside the data itself
     */
    private String sanitize(String input) {
        if (input == null) return "null";
        return input.replace("|", "");
    }
}