package main.java.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash password dengan PBKDF2-HMAC-SHA256 + salt acak (bawaan JDK, tanpa library tambahan).
 * Format tersimpan: pbkdf2$<iterasi>$<salt base64>$<hash base64>
 */
public final class PasswordUtil {
    private static final String PREFIX = "pbkdf2";
    private static final int ITERASI = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private PasswordUtil() {}

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] h = pbkdf2(password.toCharArray(), salt, ITERASI);
        Base64.Encoder enc = Base64.getEncoder();
        return PREFIX + "$" + ITERASI + "$" + enc.encodeToString(salt) + "$" + enc.encodeToString(h);
    }

    /** True jika teks sudah berupa hash buatan {@link #hash(String)}. */
    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX + "$");
    }

    public static boolean verify(String password, String stored) {
        if (!isHashed(stored)) return false;
        try {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) return false;
            int iterasi = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = pbkdf2(password.toCharArray(), salt, iterasi);
            return MessageDigest.isEqual(expected, actual); // perbandingan waktu-konstan
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterasi, HASH_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia", e);
        }
    }
}
