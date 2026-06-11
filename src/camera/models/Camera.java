package camera.models;

import camera.validation.ValidationSupport;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.nio.file.Path;

public class Camera {
    @Valid
    @NotNull
    public final Identity identity;
    @Valid
    @NotNull
    public final Connection connection;
    @Valid
    @NotNull
    public final FrameSettings frameSettings;
    @Valid
    @NotNull
    public final StreamingSettings streamingSettings;
    @Valid
    private StorageSettings storageSettings;

    @JsonCreator
    public Camera(
            @JsonProperty("identity") Identity identity,
            @JsonProperty("connection") Connection connection,
            @JsonProperty("frameSettings")
            @JsonAlias("frame")
            FrameSettings frameSettings,
            @JsonProperty("streamingSettings") StreamingSettings streamingSettings
    ) {
        this.identity = identity;
        this.connection = connection;
        this.frameSettings = frameSettings;
        this.streamingSettings = streamingSettings;

        ValidationSupport.validate(this);
    }

    public StorageSettings storageSettings() {
        return storageSettings;
    }

    public void withLocalStorage(StorageSettings rootStorage) {
        ValidationSupport.validateRequired("Root storage", rootStorage);

        Path cameraStoragePath = rootStorage.directoryPath.resolve(identity.name);

        storageSettings = new StorageSettings(cameraStoragePath, rootStorage.fileExtension);

        ValidationSupport.validate(this);
    }

    public boolean equals(Camera camera) {
        return this.identity.name.equals(camera.identity.name) &&
                this.connection.url.equals(camera.connection.url) &&
                this.frameSettings.rate == camera.frameSettings.rate &&
                this.frameSettings.size.width == camera.frameSettings.size.width &&
                this.frameSettings.size.height == camera.frameSettings.size.height &&
                this.storageSettings.directoryPath.equals(camera.storageSettings.directoryPath) &&
                this.storageSettings.fileExtension.equals(camera.storageSettings.fileExtension);
    }
}
