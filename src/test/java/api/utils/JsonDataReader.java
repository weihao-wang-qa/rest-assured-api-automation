package api.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/** Reads JSON test data stored under src/test/resources. */
public final class JsonDataReader {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonDataReader() {
        // Utility class.
    }

    public static <T> List<T> readList(String resourcePath, Class<T> itemType) {
        try (InputStream inputStream = JsonDataReader.class
                .getClassLoader()
                .getResourceAsStream(resourcePath)) {

            if (inputStream == null) {
                throw new IllegalArgumentException(
                        "Test data file was not found in src/test/resources: " + resourcePath);
            }

            return OBJECT_MAPPER.readValue(
                    inputStream,
                    OBJECT_MAPPER.getTypeFactory()
                            .constructCollectionType(List.class, itemType));
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to read test data: " + resourcePath, exception);
        }
    }
}
