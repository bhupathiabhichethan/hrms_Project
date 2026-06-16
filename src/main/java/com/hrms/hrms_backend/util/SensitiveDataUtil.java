package com.hrms.hrms_backend.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;


/*Saving:
Plain PAN + Secret Key → Encrypted PAN → DB
Retrieving masked:
DB → pan_last4 → ******234F
Retrieving full:
Encrypted PAN + Same Secret Key → Original PAN*/
@Component
public class SensitiveDataUtil {

    private final SecretKeySpec secretKeySpec;

    public SensitiveDataUtil(@Value("${app.security.secret-key}") String secretKey) {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            throw new IllegalArgumentException("Secret key must be 16, 24, or 32 characters long");
        }

        this.secretKeySpec = new SecretKeySpec(keyBytes, "AES");
    }

    public String encrypt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

            byte[] encryptedBytes = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(encryptedBytes);

        } catch (Exception e) {
            throw new RuntimeException("Error while encrypting sensitive data");
        }
    }

    public String decrypt(String encryptedValue) {
        if (encryptedValue == null || encryptedValue.isBlank()) {
            return null;
        }

        try {
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

            byte[] decodedBytes = Base64.getDecoder().decode(encryptedValue);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);

            return new String(decryptedBytes, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Error while decrypting sensitive data");
        }
    }

    public String hash(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] encodedHash = digest.digest(value.trim().getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();

            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);

                if (hex.length() == 1) {
                    hexString.append('0');
                }

                hexString.append(hex);
            }

            return hexString.toString();

        } catch (Exception e) {
            throw new RuntimeException("Error while hashing sensitive data");
        }
    }

    public String getLast4(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String cleanValue = value.trim();

        if (cleanValue.length() <= 4) {
            return cleanValue;
        }

        return cleanValue.substring(cleanValue.length() - 4);
    }

    public String mask(String last4) {
        if (last4 == null || last4.isBlank()) {
            return null;
        }

        return "******" + last4;
    }
}