package com.busapp.backend.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class QRCodeService {

    private static final String SECRET_KEY = "your-secret-key-for-qr-signing-change-this-in-production";
    private static final int QR_CODE_WIDTH = 300;
    private static final int QR_CODE_HEIGHT = 300;

    /**
     * Generate QR code content with signature for security
     * Format: BUS_TICKET::{ticketId}::{userId}::{routeId}::{timestamp}::{signature}
     */
    public String generateQRCodeContent(Long ticketId, Long userId, Long routeId, long timestamp) {
        String data = String.format("BUS_TICKET::%d::%d::%d::%d", ticketId, userId, routeId, timestamp);
        String signature = generateSignature(data);
        return data + "::" + signature;
    }

    /**
     * Validate QR code content and verify signature
     */
    public boolean validateQRCode(String qrContent) {
        try {
            String[] parts = qrContent.split("::");
            if (parts.length != 6 || !parts[0].equals("BUS_TICKET")) {
                return false;
            }

            // Reconstruct data without signature
            String data = String.format("%s::%s::%s::%s::%s", parts[0], parts[1], parts[2], parts[3], parts[4]);
            String providedSignature = parts[5];
            String calculatedSignature = generateSignature(data);

            return calculatedSignature.equals(providedSignature);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Extract ticket ID from QR code
     */
    public Long extractTicketId(String qrContent) {
        try {
            String[] parts = qrContent.split("::");
            if (parts.length == 6 && parts[0].equals("BUS_TICKET")) {
                return Long.parseLong(parts[1]);
            }
        } catch (Exception e) {
            // Invalid format
        }
        return null;
    }

    /**
     * Extract user ID from QR code
     */
    public Long extractUserId(String qrContent) {
        try {
            String[] parts = qrContent.split("::");
            if (parts.length == 6 && parts[0].equals("BUS_TICKET")) {
                return Long.parseLong(parts[2]);
            }
        } catch (Exception e) {
            // Invalid format
        }
        return null;
    }

    /**
     * Check if QR code has expired based on timestamp
     * Default expiration: 30 minutes
     */
    public boolean isExpired(String qrContent, long expirationMillis) {
        try {
            String[] parts = qrContent.split("::");
            if (parts.length == 6) {
                long timestamp = Long.parseLong(parts[4]);
                long currentTime = System.currentTimeMillis();
                return (currentTime - timestamp) > expirationMillis;
            }
        } catch (Exception e) {
            return true;
        }
        return true;
    }

    /**
     * Generate QR code image as Base64 string for easy transmission
     */
    public String generateQRCodeImage(String content) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    QR_CODE_WIDTH,
                    QR_CODE_HEIGHT,
                    hints);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            byte[] imageBytes = outputStream.toByteArray();

            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code image", e);
        }
    }

    /**
     * Generate HMAC signature for QR code security
     */
    private String generateSignature(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash).substring(0, 16); // Use first 16 chars
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }
}
