package com.p2p.framework.security;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;

/**
 * Layer 1: The Math.
 * Handles authenticated encryption (AES-GCM).
 */
public class CryptoEngine {
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH_BIT = 128;
    private static final int IV_LENGTH_BYTE = 12;

    /**
     * Encrypts raw bytes using a 256-bit session key.
     * Returns [IV (12 bytes)] + [Ciphertext] + [Auth Tag (16 bytes)]
     */
    public byte[] encrypt(byte[] rawData, byte[] sessionKey) throws Exception {
        byte[] iv = new byte[IV_LENGTH_BYTE];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        SecretKeySpec keySpec = new SecretKeySpec(sessionKey, "AES");

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, spec);
        byte[] ciphertext = cipher.doFinal(rawData);

        // Append IV to the start so the receiver knows it
        byte[] encryptedPayload = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, encryptedPayload, 0, iv.length);
        System.arraycopy(ciphertext, 0, encryptedPayload, iv.length, ciphertext.length);
        
        return encryptedPayload;
    }

    /**
     * Decrypts bytes produced by the encrypt method.
     */
    public byte[] decrypt(byte[] encryptedPayload, byte[] sessionKey) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        SecretKeySpec keySpec = new SecretKeySpec(sessionKey, "AES");

        // Extract IV from the start
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BIT, encryptedPayload, 0, IV_LENGTH_BYTE);

        cipher.init(Cipher.DECRYPT_MODE, keySpec, spec);
        return cipher.doFinal(encryptedPayload, IV_LENGTH_BYTE, encryptedPayload.length - IV_LENGTH_BYTE);
    }
}