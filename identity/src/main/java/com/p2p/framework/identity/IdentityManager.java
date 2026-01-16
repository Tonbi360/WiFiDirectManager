package com.p2p.framework.identity;

import android.content.Context;

/**
 * The main entry point for the Identity Module.
 * Coordinates Crypto, Device, and User identities.
 */
public class IdentityManager {
    private final CryptoIdentity crypto;
    private final DeviceIdentity device;
    private final UserIdentity user;

    public IdentityManager(Context context) {
        // Initialize the three layers
        this.crypto = new CryptoIdentity();
        this.device = new DeviceIdentity(context);
        this.user = new UserIdentity(context);
    }

    /**
     * Creates a complete profile of the local user.
     */
    public IdentityProfile getMyProfile() {
        return new IdentityProfile(
                user.getUsername(),
                crypto.getPublicKeyString(),
                device.getDeviceId(),
                device.getDeviceModel(),
                crypto.getIdentityFingerprint()
        );
    }

    public String getUsername() {
        return user.getUsername();
    }

    public void setUsername(String newName) {
        user.setUsername(newName);
    }

    public String getIdentityFingerprint() {
        return crypto.getIdentityFingerprint();
    }
}