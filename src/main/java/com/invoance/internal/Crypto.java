package com.invoance.internal;

import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;

/**
 * Cryptographic primitives used by the client-side verify paths: SHA-256 (hex)
 * and raw-key Ed25519 verification.
 *
 * @internal
 */
public final class Crypto {

    // DER SPKI prefix for a raw 32-byte Ed25519 public key (RFC 8410).
    private static final byte[] SPKI_ED25519_PREFIX = hexToBytes("302a300506032b6570032100");

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private Crypto() {}

    /** Lowercase-hex SHA-256 digest of the given bytes. */
    public static String sha256Hex(byte[] input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return bytesToHex(md.digest(input));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    /**
     * Verify an Ed25519 signature over {@code message} using a raw 32-byte public
     * key. Never throws — returns {@code false} on any failure.
     */
    public static boolean ed25519Verify(byte[] message, byte[] signature, byte[] rawPublicKey) {
        try {
            byte[] der = new byte[SPKI_ED25519_PREFIX.length + rawPublicKey.length];
            System.arraycopy(SPKI_ED25519_PREFIX, 0, der, 0, SPKI_ED25519_PREFIX.length);
            System.arraycopy(rawPublicKey, 0, der, SPKI_ED25519_PREFIX.length, rawPublicKey.length);

            KeyFactory kf = KeyFactory.getInstance("Ed25519");
            PublicKey pk = kf.generatePublic(new X509EncodedKeySpec(der));

            Signature sig = Signature.getInstance("Ed25519");
            sig.initVerify(pk);
            sig.update(message);
            return sig.verify(signature);
        } catch (Exception e) {
            return false;
        }
    }

    public static String bytesToHex(byte[] bytes) {
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int b = bytes[i] & 0xFF;
            out[i * 2] = HEX[b >>> 4];
            out[i * 2 + 1] = HEX[b & 0x0F];
        }
        return new String(out);
    }

    public static byte[] hexToBytes(String hex) {
        int len = hex.length();
        if ((len & 1) != 0) {
            throw new IllegalArgumentException("hex string has odd length");
        }
        byte[] out = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(hex.charAt(i), 16);
            int lo = Character.digit(hex.charAt(i + 1), 16);
            if (hi < 0 || lo < 0) {
                throw new IllegalArgumentException("invalid hex character in: " + hex);
            }
            out[i / 2] = (byte) ((hi << 4) | lo);
        }
        return out;
    }
}
