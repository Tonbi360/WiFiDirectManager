package com.p2p.framework.identity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.UUID;

/**
 * Manages the "Body" - The physical device identity.
 * Generates a unique ID for this installation and identifies the hardware model.
 */
public class DeviceIdentity {
    private static final String PREFS_NAME = "device_identity_prefs";
    private static final String KEY_DEVICE_ID = "unique_device_id";
    
    private final String deviceId;
    private final String deviceModel;

    public DeviceIdentity(Context context) {
        this.deviceId = getOrGenerateId(context);
        this.deviceModel = Build.MANUFACTURER + " " + Build.MODEL;
    }

    /**
     * Retrieves the stored UUID or generates a new one if it's the first run.
     */
    private String getOrGenerateId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String id = prefs.getString(KEY_DEVICE_ID, null);
        
        if (id == null) {
            id = UUID.randomUUID().toString();
            prefs.edit().putString(KEY_DEVICE_ID, id).apply();
        }
        return id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    /**
     * Returns a short version of the device ID for compact handshakes.
     */
    public String getShortDeviceId() {
        return deviceId.substring(0, 8).toUpperCase();
    }
}