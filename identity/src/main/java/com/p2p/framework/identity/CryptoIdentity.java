package com.p2p.framework.identity;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;

/**
 * Manages the "Soul" - Cryptographic identity.
 * Uses Android Keystore to ensure private keys never leave the device hardware.
 */
public class CryptoIdentity {
    private static final String TAG = "CryptoIdentity";
    private static final String KEY_ALIAS = "p2p_identity_key";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";

    public CryptoIdentity() {
        ensureKeysExist();
    }

    /**
     * Generates an Elliptic Curve keypair if it doesn't exist.
     */
    private void ensureKeysExist() {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);

            if (!keyStore.containsAlias(KEY_ALIAS)) {
                Log.d(TAG, "Generating new cryptographic identity...");
                KeyPairGenerator kpg = KeyPairGenerator.getInstance(
                        KeyProperties.KEY_ALGORITHM_EC, KEYSTORE_PROVIDER);

                kpg.initialize(new KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_SIGN | KeyProperties.PURPOSE_VERIFY)
                        .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"))
                        .setDigests(KeyProperties.DIGEST_SHA256)
                        .build());

                kpg.generateKeyPair();
                Log.d(TAG, "Identity keys generated successfully.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize identity keys: " + e.getMessage());
        }
    }

    /**
     * Returns the Public Key as a Base64 string for sharing via Handshake/QR.
     */
    public String getPublicKeyString() {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            PublicKey publicKey = keyStore.getCertificate(KEY_ALIAS).getPublicKey();
            return Base64.encodeToString(publicKey.getEncoded(), Base64.NO_WRAP);
        } catch (Exception e) {
            Log.e(TAG, "Could not retrieve public key: " + e.getMessage());
            return null;
        }
    }

    /**
     * Returns a short Fingerprint (Hash) of the public key.
     * This acts as the "Unique ID" that users can compare.
     */
    public String getIdentityFingerprint() {
        String key = getPublicKeyString();
        if (key == null) return "unknown";
        // Simple hash for display purposes
        return String.format("%08X", key.hashCode());
    }
}