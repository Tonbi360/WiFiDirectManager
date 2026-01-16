package com.p2p.framework.security;

import android.util.Base64;
import android.util.Log;

import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.KeyAgreement;

/**
 * Layer 2: The Handshake.
 * Uses ECDH to derive a shared secret between two peers.
 */
public class SessionNegotiator {
    private static final String TAG = "SessionNegotiator";

    /**
     * Derives a 256-bit AES session key using the local private key 
     * and the remote peer's public key.
     */
    public byte[] deriveSessionKey(PrivateKey localPrivate, String remotePublicBase64) {
        try {
            // 1. Decode the remote public key
            byte[] publicBytes = Base64.decode(remotePublicBase64, Base64.NO_WRAP);
            KeyFactory kf = KeyFactory.getInstance("EC");
            PublicKey remotePublic = kf.generatePublic(new X509EncodedKeySpec(publicBytes));

            // 2. Perform ECDH Key Agreement
            KeyAgreement agreement = KeyAgreement.getInstance("ECDH");
            agreement.init(localPrivate);
            agreement.doPhase(remotePublic, true);
            byte[] sharedSecret = agreement.generateSecret();

            // 3. Hash the secret to get a fixed-length 256-bit AES key
            // This is our simple Key Derivation Function (KDF)
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return sha256.digest(sharedSecret);

        } catch (Exception e) {
            Log.e(TAG, "Key negotiation failed: " + e.getMessage());
            return null;
        }
    }
}