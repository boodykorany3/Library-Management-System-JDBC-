package com.library.config;

public final class DatabaseConfig {
    private static final String DATABASE_URL_OVERRIDE = firstNotBlank("LIB_DB_URL");
    private static final String HOST = readNotBlank("LIB_DB_HOST", "localhost");
    private static final String PORT = readNotBlank("LIB_DB_PORT", "3306");
    private static final String DB_NAME = readNotBlank("LIB_DB_NAME", "library_management");
    private static final String USER = firstNotBlankOrDefault("root", "LIB_DB_USER", "POS_DB_USER");
    private static final String PASSWORD = firstPresentOrDefault("", "LIB_DB_PASSWORD", "POS_DB_PASS");

    private DatabaseConfig() {
    }

    private static String readNotBlank(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }

    private static String firstNotBlank(String... keys) {
        for (String key : keys) {
            String value = System.getenv(key);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private static String firstNotBlankOrDefault(String defaultValue, String... keys) {
        String value = firstNotBlank(keys);
        if (value == null) {
            return defaultValue;
        }
        return value;
    }

    private static String firstPresentOrDefault(String defaultValue, String... keys) {
        for (String key : keys) {
            String value = System.getenv(key);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }

    public static boolean isDatabaseUrlOverrideEnabled() {
        return DATABASE_URL_OVERRIDE != null;
    }

    public static String getServerUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT
                + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    public static String getDatabaseUrl() {
        if (isDatabaseUrlOverrideEnabled()) {
            return DATABASE_URL_OVERRIDE;
        }
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    public static String getDatabaseName() {
        return DB_NAME;
    }

    public static String getUser() {
        return USER;
    }

    public static String getPassword() {
        return PASSWORD;
    }
}
