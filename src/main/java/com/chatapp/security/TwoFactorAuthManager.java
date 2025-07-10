package com.chatapp.security;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import de.taimos.totp.TOTP;
import org.apache.commons.codec.binary.Base32;
import org.apache.commons.codec.binary.Hex;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.SecureRandom;

/**
 * Two-Factor Authentication manager using TOTP (Time-based One-Time Password)
 */
public class TwoFactorAuthManager {
    
    private static final String ISSUER = "ChatApp";
    private static final int SECRET_SIZE = 10;
    private static final int QR_CODE_SIZE = 200;
    
    /**
     * Generate a new secret key for TOTP
     */
    public static String generateSecretKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[SECRET_SIZE];
        random.nextBytes(bytes);
        Base32 base32 = new Base32();
        return base32.encodeToString(bytes);
    }
    
    /**
     * Generate QR Code data URL for Google Authenticator
     */
    public static String getGoogleAuthenticatorBarCode(String secretKey, String account, String issuer) {
        try {
            return "otpauth://totp/"
                    + URLEncoder.encode(issuer + ":" + account, "UTF-8").replace("+", "%20")
                    + "?secret=" + URLEncoder.encode(secretKey, "UTF-8").replace("+", "%20")
                    + "&issuer=" + URLEncoder.encode(issuer, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }
    
    /**
     * Generate QR Code image as byte array
     */
    public static byte[] createQRCode(String barCodeData, int width, int height) 
            throws WriterException, IOException {
        BitMatrix matrix = new MultiFormatWriter().encode(barCodeData, BarcodeFormat.QR_CODE, width, height);
        
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
            return outputStream.toByteArray();
        }
    }
    
    /**
     * Generate current TOTP code
     */
    public static String getTOTPCode(String secretKey) {
        Base32 base32 = new Base32();
        byte[] bytes = base32.decode(secretKey);
        String hexKey = Hex.encodeHexString(bytes);
        return TOTP.getOTP(hexKey);
    }
    
    /**
     * Verify TOTP code
     */
    public static boolean verifyCode(String secretKey, String code) {
        try {
            String generatedCode = getTOTPCode(secretKey);
            return generatedCode.equals(code);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Setup 2FA for a user
     */
    public static TwoFactorSetup setupTwoFactor(String username, String email) {
        String secretKey = generateSecretKey();
        String account = username + " (" + email + ")";
        String qrCodeData = getGoogleAuthenticatorBarCode(secretKey, account, ISSUER);
        
        try {
            byte[] qrCodeImage = createQRCode(qrCodeData, QR_CODE_SIZE, QR_CODE_SIZE);
            return new TwoFactorSetup(secretKey, qrCodeData, qrCodeImage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }
    
    /**
     * Data class for 2FA setup information
     */
    public static class TwoFactorSetup {
        private final String secretKey;
        private final String qrCodeData;
        private final byte[] qrCodeImage;
        
        public TwoFactorSetup(String secretKey, String qrCodeData, byte[] qrCodeImage) {
            this.secretKey = secretKey;
            this.qrCodeData = qrCodeData;
            this.qrCodeImage = qrCodeImage;
        }
        
        public String getSecretKey() { return secretKey; }
        public String getQrCodeData() { return qrCodeData; }
        public byte[] getQrCodeImage() { return qrCodeImage; }
    }
    
    /**
     * Generate backup codes for recovery
     */
    public static String[] generateBackupCodes(int count) {
        SecureRandom random = new SecureRandom();
        String[] codes = new String[count];
        
        for (int i = 0; i < count; i++) {
            codes[i] = String.format("%08d", random.nextInt(100000000));
        }
        
        return codes;
    }
}
