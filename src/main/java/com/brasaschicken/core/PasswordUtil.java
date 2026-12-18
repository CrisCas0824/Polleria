package com.brasaschicken.core;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {

    private static final int ITERACIONES = 65536;
    private static final int KEY_BITS = 256;
    private static final String PREFIJO = "pbkdf2$";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    public static String hash(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("Clave invalida.");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] derived = pbkdf2(plain.toCharArray(), salt, ITERACIONES);
        return PREFIJO + ITERACIONES + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(derived);
    }

    public static boolean matches(String plain, String stored) {
        if (plain == null || stored == null || stored.isEmpty()) {
            return false;
        }
        if (stored.startsWith(PREFIJO)) {
            String[] parts = stored.split("\\$");
            if (parts.length != 4) {
                return false;
            }
            int iter = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            byte[] actual = pbkdf2(plain.toCharArray(), salt, iter);
            return MessageDigest.isEqual(expected, actual);
        }
        return false;
    }

    private static byte[] pbkdf2(char[] chars, byte[] salt, int iter) {
        try {
            PBEKeySpec spec = new PBEKeySpec(chars, salt, iter, KEY_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Error al procesar hash de clave", e);
        }
    }
}
