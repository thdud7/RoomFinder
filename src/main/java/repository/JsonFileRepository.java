package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Base repository that persists entities as JSON arrays under src/main/resources/data.
 */
public abstract class JsonFileRepository<T> {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private final Path dataFile;
    private final TypeReference<List<T>> typeReference;

    protected JsonFileRepository(String dataFileName, TypeReference<List<T>> typeReference) {
        this.dataFile = Path.of("src", "main", "resources", "data", dataFileName);
        this.typeReference = typeReference;
        ensureFile();
    }

    private void ensureFile() {
        try {
            Files.createDirectories(dataFile.getParent());
            if (!Files.exists(dataFile)) {
                Files.writeString(dataFile, "[]");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize data file: " + dataFile, e);
        }
    }

    protected synchronized List<T> readAll() {
        try {
            String content = Files.readString(dataFile);
            if (content.isBlank()) {
                return new ArrayList<>();
            }
            List<T> data = OBJECT_MAPPER.readValue(content, typeReference);
            return new ArrayList<>(data);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read data file: " + dataFile, e);
        }
    }

    protected synchronized void writeAll(List<T> data) {
        try {
            OBJECT_MAPPER.writeValue(dataFile.toFile(), data);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write data file: " + dataFile, e);
        }
    }
}
