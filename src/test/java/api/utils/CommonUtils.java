package api.utils;

import io.github.cdimascio.dotenv.Dotenv;

/** Shared helpers for test configuration. */
public final class CommonUtils {
    private static final Dotenv ENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private CommonUtils() {
        // Utility class.
    }

    /**
     * Gets a non-blank configuration value from the system environment or, as a fallback, .env.
     *
     * @param key configuration key
     * @return the configured value
     * @throws IllegalStateException when the value is absent or blank in both sources
     */
    public static String requiredValue(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = ENV.get(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }
}
