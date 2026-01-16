package com.p2p.framework.identity;

/**
 * A snapshot of a complete identity.
 * Combines Soul (Crypto), Body (Device), and Outfit (User).
 */
public class IdentityProfile {
    public final String username;
    public final String publicKey;
    public final String deviceId;
    public final String deviceModel;
    public final String fingerprint;

    public IdentityProfile(String username, String publicKey, String deviceId, String deviceModel, String fingerprint) {
        this.username = username;
        this.publicKey = publicKey;
        this.deviceId = deviceId;
        this.deviceModel = deviceModel;
        this.fingerprint = fingerprint;
    }

    @Override
    public String toString() {
        return "Profile[" + username + " | " + deviceModel + " | ID:" + fingerprint + "]";
    }
}