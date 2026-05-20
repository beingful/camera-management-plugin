package data.configuration;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Configuration<T> {
    public final Path path;
    private final TypeReference<T> type;
    private final ObjectMapper objectMapper;
    private T configuration;

    public Configuration(Path configurationPath, TypeReference<T> configurationType, JsonFactory jsonFactory) {
        if (configurationPath == null) {
            throw new IllegalArgumentException("Configuration path must not be null.");
        }

        if (configurationType == null) {
            throw new IllegalArgumentException("Configuration type must not be null.");
        }

        if (jsonFactory == null) {
            throw new IllegalArgumentException("Json factory must not be null.");
        }

        this.path = configurationPath;
        this.type = configurationType;
        this.objectMapper = new ObjectMapper(jsonFactory);
    }

    public T reload() throws IOException {
        if (!Files.isRegularFile(path)) {
            throw new IOException("Configuration file does not exist: " + path);
        }

        configuration = objectMapper.readValue(path.toFile(), type);

        return configuration;
    }

    public T getConfiguration() throws IOException {
        if (configuration == null) {
            return reload();
        }

        return configuration;
    }
}
