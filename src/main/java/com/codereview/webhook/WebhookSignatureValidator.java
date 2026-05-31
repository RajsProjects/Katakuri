package com.codereview.webhook;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
@Slf4j
public class WebhookSignatureValidator {

    private static final String ALGORITHM = "HmacSHA256";
    private static final String PREFIX    = "sha256=";

    private final byte[] secretBytes;

    public WebhookSignatureValidator(
            @Value("${app.github.webhook-secret}") String secret) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
    }

    public boolean isValid(byte[] payload, String signature) {
        if (signature == null || !signature.startsWith(PREFIX)) {
            return false;
        }
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secretBytes, ALGORITHM));
            String expected = bytesToHex(mac.doFinal(payload));
            String received = signature.substring(PREFIX.length());
            return MessageDigest.isEqual(
                    hexToBytes(expected),
                    hexToBytes(received));
        } catch (Exception e) {
            log.error("Signature validation error", e);
            return false;
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private byte[] hexToBytes(String hex) {
        int    len   = hex.length();
        byte[] bytes = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    +  Character.digit(hex.charAt(i + 1), 16));
        }
        return bytes;
    }
}