package edu.univ.erp.app;

import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final Properties P = new Properties();
    static {
        try (InputStream is = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (is == null) {
                throw new RuntimeException("CRITICAL: 'application.properties' NOT FOUND on the classpath! " +
                        "Please ensure it is located in the build output directory (e.g., 'out/').");
            }
            P.load(is);
        } catch (Exception e) {
            System.err.println("AppConfig Load Error: " + e.getMessage());
            throw new RuntimeException("Cant load application.properties", e);
        }
    }

    public static String get(String key) {
        return P.getProperty(key);
    }
}
