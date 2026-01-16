package com.p2p.framework.security;

import java.security.KeyStore;
import java.security.PrivateKey;

/**
 * The entry point for the Security Module.
 * Bridges Identity and Encryption.
 */
public class SecurityModule {
    private final SessionNegotiator negotiator;
    private static final String KEY_ALIAS = "p2p_identity_key";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";

    public SecurityModule() {
        this.negotiator = new SessionNegotiator();
    }

    /**
     * Creates a SecureChannel by performing a handshake with a remote public key.
     */
    public SecureChannel establishSecureChannel(String remotePublicKey) {
        try {
            // Get local private key from Android Keystore
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            
            KeyStore.PrivateKeyEntry entry = (KeyStore.PrivateKeyEntry) 
                    keyStore.getEntry(KEY_ALIAS, null);
            
            if (entry == null) return null;

            PrivateKey localPrivate = entry.getPrivateKey();
            byte[] sessionKey = negotiator.deriveSessionKey(localPrivate, remotePublicKey);

            if (sessionKey != null) {
                return new SecureChannel(sessionKey);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}