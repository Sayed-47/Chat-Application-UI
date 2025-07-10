package com.chatapp.client;

import java.util.prefs.Preferences;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles secure storage and retrieval of login credentials using Java Preferences API.
 * Credentials are encrypted before storage for security.
 */
public class LoginStorage {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginStorage.class);
    
    private static final String PREF_USERNAME = "saved_username";
    private static final String PREF_PASSWORD = "saved_password_encrypted";
    private static final String PREF_REMEMBER = "remember_login";
    private static final String PREF_ENCRYPTION_KEY = "encryption_key";
    private static final String PREF_AUTO_LOGIN = "auto_login";
    private static final String ENCRYPTION_ALGORITHM = "AES";
    
    private final Preferences prefs;
    private SecretKey encryptionKey;
    
    /**
     * Creates a new LoginStorage instance
     */
    public LoginStorage() {
        this.prefs = Preferences.userNodeForPackage(LoginStorage.class);
        initializeEncryptionKey();
    }
    
    /**
     * Initializes or loads the encryption key for password storage
     */
    private void initializeEncryptionKey() {
        try {
            String keyStr = prefs.get(PREF_ENCRYPTION_KEY, null);
            if (keyStr == null) {
                // Generate new key
                KeyGenerator keyGen = KeyGenerator.getInstance(ENCRYPTION_ALGORITHM);
                keyGen.init(128); // Use 128-bit for broader compatibility
                encryptionKey = keyGen.generateKey();
                
                // Save key
                String encodedKey = Base64.getEncoder().encodeToString(encryptionKey.getEncoded());
                prefs.put(PREF_ENCRYPTION_KEY, encodedKey);
                logger.debug("Generated new encryption key for login storage");
            } else {
                // Load existing key
                byte[] decodedKey = Base64.getDecoder().decode(keyStr);
                encryptionKey = new SecretKeySpec(decodedKey, ENCRYPTION_ALGORITHM);
                logger.debug("Loaded existing encryption key for login storage");
            }
        } catch (Exception e) {
            logger.error("Failed to initialize encryption for login storage", e);
            // Fallback: clear all stored data and create new key
            clearCredentials();
            try {
                KeyGenerator keyGen = KeyGenerator.getInstance(ENCRYPTION_ALGORITHM);
                keyGen.init(128);
                encryptionKey = keyGen.generateKey();
                String encodedKey = Base64.getEncoder().encodeToString(encryptionKey.getEncoded());
                prefs.put(PREF_ENCRYPTION_KEY, encodedKey);
            } catch (Exception ex) {
                throw new RuntimeException("Failed to create fallback encryption key", ex);
            }
        }
    }
    
    /**
     * Saves login credentials securely
     * @param username The username to save
     * @param password The password to save (will be encrypted)
     * @param rememberLogin Whether to remember the login
     * @param autoLogin Whether to enable auto-login
     */
    public void saveCredentials(String username, String password, boolean rememberLogin, boolean autoLogin) {
        try {
            if (rememberLogin && username != null && password != null) {
                prefs.put(PREF_USERNAME, username);
                
                // Encrypt password
                Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
                cipher.init(Cipher.ENCRYPT_MODE, encryptionKey);
                byte[] encryptedPassword = cipher.doFinal(password.getBytes("UTF-8"));
                String encodedPassword = Base64.getEncoder().encodeToString(encryptedPassword);
                
                prefs.put(PREF_PASSWORD, encodedPassword);
                prefs.putBoolean(PREF_REMEMBER, true);
                prefs.putBoolean(PREF_AUTO_LOGIN, autoLogin);
                
                logger.info("Saved login credentials for user: {}", username);
            } else {
                clearCredentials();
            }
        } catch (Exception e) {
            logger.error("Failed to save credentials", e);
            // Clear potentially corrupted data
            clearCredentials();
        }
    }
    
    /**
     * Retrieves saved username
     * @return Saved username or null if not available
     */
    public String getSavedUsername() {
        if (prefs.getBoolean(PREF_REMEMBER, false)) {
            return prefs.get(PREF_USERNAME, null);
        }
        return null;
    }
    
    /**
     * Retrieves saved password (decrypted)
     * @return Saved password or null if not available
     */
    public String getSavedPassword() {
        try {
            if (prefs.getBoolean(PREF_REMEMBER, false)) {
                String encodedPassword = prefs.get(PREF_PASSWORD, null);
                if (encodedPassword != null) {
                    byte[] encryptedPassword = Base64.getDecoder().decode(encodedPassword);
                    
                    Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
                    cipher.init(Cipher.DECRYPT_MODE, encryptionKey);
                    byte[] decryptedPassword = cipher.doFinal(encryptedPassword);
                    
                    return new String(decryptedPassword, "UTF-8");
                }
            }
            return null;
        } catch (Exception e) {
            logger.warn("Failed to decrypt saved password, clearing stored credentials", e);
            // If decryption fails, clear stored credentials
            clearCredentials();
            return null;
        }
    }
    
    /**
     * Checks if login should be remembered
     * @return true if login should be remembered
     */
    public boolean shouldRememberLogin() {
        return prefs.getBoolean(PREF_REMEMBER, false);
    }
    
    /**
     * Checks if auto-login is enabled
     * @return true if auto-login is enabled
     */
    public boolean shouldAutoLogin() {
        return prefs.getBoolean(PREF_AUTO_LOGIN, false);
    }
    
    /**
     * Clears all saved credentials
     */
    public void clearCredentials() {
        prefs.remove(PREF_USERNAME);
        prefs.remove(PREF_PASSWORD);
        prefs.putBoolean(PREF_REMEMBER, false);
        prefs.putBoolean(PREF_AUTO_LOGIN, false);
        logger.info("Cleared saved login credentials");
    }
    
    /**
     * Saved login credentials data class
     */
    public static class SavedCredentials {
        private final String username;
        private final String password;
        private final boolean rememberLogin;
        private final boolean autoLogin;
        
        public SavedCredentials(String username, String password, boolean rememberLogin, boolean autoLogin) {
            this.username = username;
            this.password = password;
            this.rememberLogin = rememberLogin;
            this.autoLogin = autoLogin;
        }
        
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public boolean shouldRememberLogin() { return rememberLogin; }
        public boolean shouldAutoLogin() { return autoLogin; }
    }
    
    /**
     * Gets all saved credentials
     * @return SavedCredentials object or null if no credentials saved
     */
    public SavedCredentials getSavedCredentials() {
        String username = getSavedUsername();
        String password = getSavedPassword();
        
        if (username != null && password != null) {
            return new SavedCredentials(
                username, 
                password, 
                shouldRememberLogin(), 
                shouldAutoLogin()
            );
        }
        return null;
    }
}
