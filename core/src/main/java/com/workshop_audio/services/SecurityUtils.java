package com.workshop.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SecurityUtils {

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            // byte to the hex
            StringBuilder hexString = new StringBuilder();
            for (byte secondValue : encodedHash) {
                String hex = Integer.toHexString(0xff & secondValue);
                if (hex.length() == 1) hex = "0" + hex;
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new RuntimeException("SHA256 Not Found!", exception);
        }
    }
}
