// Author: Mifong Noel, Mbita Serge (Team 6) | Part: access
package com.team6.mifongnoel_mbitaserge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/** Passwords are never stored as text. We store "salt:hash". */
public class PasswordUtil {

    public static String hash(String password) {
        byte[] salt = new byte[8];
        new SecureRandom().nextBytes(salt);          // random salt so equal passwords look different
        String saltHex = toHex(salt);
        return saltHex + ":" + sha256(saltHex + password);
    }

    public static boolean matches(String password, String stored) {
        if (stored == null || !stored.contains(":")) {
            return false;
        }
        String[] parts = stored.split(":", 2);
        return sha256(parts[0] + password).equals(parts[1]);
    }

    private static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
