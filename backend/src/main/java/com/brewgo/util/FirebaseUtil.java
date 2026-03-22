package com.brewgo.util;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;

import java.io.InputStream;
import java.util.logging.Logger;

public class FirebaseUtil {

    private static final Logger log = Logger.getLogger(FirebaseUtil.class.getName());
    private static boolean initialized = false;

    public static synchronized void initialize() {
        if (initialized) return;
        if (!FirebaseApp.getApps().isEmpty()) {
            initialized = true;
            return;
        }
        try (InputStream sa = FirebaseUtil.class.getClassLoader()
                .getResourceAsStream("firebase-service-account.json")) {
            if (sa == null) {
                log.warning("firebase-service-account.json not found — token verification bypassed (dev mode).");
                return;
            }
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(sa))
                    .build();
            FirebaseApp.initializeApp(options);
            initialized = true;
            log.info("Firebase Admin SDK initialized successfully.");
        } catch (Exception e) {
            log.warning("Firebase init failed: " + e.getMessage() + " — running in dev mode.");
        }
    }

    /**
     * Verifies a Firebase ID token and returns the Firebase UID.
     * Returns "dev_bypass" when Firebase is not configured (dev mode).
     * Returns null when the token is invalid.
     */
    public static String verifyToken(String idToken) {
        if (!initialized || FirebaseApp.getApps().isEmpty()) {
            // Dev bypass — Firebase not configured
            return "dev_bypass";
        }
        try {
            FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(idToken);
            return decoded.getUid();
        } catch (Exception e) {
            return null;
        }
    }
}
