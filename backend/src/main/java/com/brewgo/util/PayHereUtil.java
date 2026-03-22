package com.brewgo.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility for PayHere hash generation and notification verification.
 *
 * Required environment variables:
 *   PAYHERE_MERCHANT_ID     – your PayHere merchant ID (public)
 *   PAYHERE_MERCHANT_SECRET – your PayHere merchant secret (keep server-side only)
 */
public class PayHereUtil {

    public static final String MERCHANT_ID =
            System.getenv("PAYHERE_MERCHANT_ID") != null
            ? System.getenv("PAYHERE_MERCHANT_ID")
            : "";

    private static final String MERCHANT_SECRET =
            System.getenv("PAYHERE_MERCHANT_SECRET") != null
            ? System.getenv("PAYHERE_MERCHANT_SECRET")
            : "";

    /**
     * Generate the hash required by the PayHere Android SDK before starting payment.
     * Formula: MD5(merchant_id + order_id + formatAmount(amount) + currency + MD5(secret).toUpperCase())
     */
    public static String generateInitHash(String orderId, double amount, String currency) {
        String secretHash = md5(MERCHANT_SECRET).toUpperCase();
        String raw = MERCHANT_ID + orderId + formatAmount(amount) + currency + secretHash;
        return md5(raw).toUpperCase();
    }

    /**
     * Verify the md5sig sent by PayHere in the payment notification.
     * Formula: MD5(merchant_id + order_id + payhere_amount + payhere_currency + status_code + MD5(secret).toUpperCase())
     */
    public static boolean verifyNotifyHash(String orderId, String payhereAmount,
                                           String payhereCurrency, String statusCode,
                                           String receivedMd5sig) {
        String secretHash = md5(MERCHANT_SECRET).toUpperCase();
        String raw = MERCHANT_ID + orderId + payhereAmount + payhereCurrency + statusCode + secretHash;
        String expected = md5(raw).toUpperCase();
        return expected.equalsIgnoreCase(receivedMd5sig);
    }

    /** Format amount to 2 decimal places as required by PayHere (e.g. 1500.0 → "1500.00"). */
    public static String formatAmount(double amount) {
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static boolean isConfigured() {
        return !MERCHANT_ID.isEmpty() && !MERCHANT_SECRET.isEmpty();
    }

    // ── internal ──────────────────────────────────────────────────────────────

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(32);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 not available", e);
        }
    }
}
