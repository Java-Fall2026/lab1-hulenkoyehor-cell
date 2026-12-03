package ua.fitness.storage;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Generic file storage supporting JSON and YAML formats with ISO-8601 date formatting.
 *
 * @param <T> domain entity type
 */
public class FileStorage<T> {

    private final Class<T> type;
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;

    public FileStorage(Class<T> type) {
        this.type = Objects.requireNonNull(type, "Target class type must not be null");
        this.jsonMapper = configureMapper(new ObjectMapper());
        this.yamlMapper = configureMapper(new ObjectMapper(new YAMLFactory()));
    }

    private ObjectMapper configureMapper(ObjectMapper mapper) {
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }

    private ObjectMapper selectMapper(Path file) {
        DataFormat format = DataFormat.fromPath(file);
        return switch (format) {
            case JSON -> jsonMapper;
            case YAML -> yamlMapper;
        };
    }

    /**
     * Loads a list of entities from a JSON or YAML file.
     *
     * @param file source file path
     * @return list of deserialized entities
     * @throws IOException if reading or parsing fails
     */
    public List<T> load(Path file) throws IOException {
        ObjectMapper mapper = selectMapper(file);
        if (!Files.exists(file)) {
            throw new IOException("Data file does not exist: " + file);
        }
        if (Files.size(file) == 0) {
            return Collections.emptyList();
        }
        JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
        List<T> result = mapper.readValue(file.toFile(), listType);
        return result != null ? result : Collections.emptyList();
    }

    /**
     * Saves a list of entities into a JSON or YAML file.
     *
     * @param file  destination file path
     * @param items entities to serialize
     * @throws IOException if writing fails
     */
    public void save(Path file, List<T> items) throws IOException {
        Objects.requireNonNull(items, "Items list must not be null");
        ObjectMapper mapper = selectMapper(file);
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        mapper.writeValue(file.toFile(), items);
    }
}