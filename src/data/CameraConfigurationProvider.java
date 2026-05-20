package data;

import camera.Camera;
import camera.CameraSet;
import camera.LocalStorage;
import data.configuration.IConfigurationManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CameraConfigurationProvider implements IDataProvider<Camera> {
    private final IConfigurationManager<CameraSet> configurationFileManager;

    public CameraConfigurationProvider(IConfigurationManager<CameraSet> configurationFileManager) {
        if (configurationFileManager == null) {
            throw new IllegalArgumentException("Configuration file manager must not be null.");
        }

        this.configurationFileManager = configurationFileManager;
    }

    @Override
    public List<Camera> getAll() {
        List<Camera> cameras = new ArrayList<Camera>();

        try {
            CameraSet cameraSet = configurationFileManager.getConfiguration();

            cameras = cameraSet.cameras()
                    .stream()
                    .map(camera -> withLocalStorage(camera, cameraSet.localStorage()))
                    .toList();
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }

        return cameras;
    }

    @Override
    public Camera getById(int id) {
        Camera camera = null;

        try {
            camera = getAll().stream()
                    .filter(configuration -> configuration.identity().id() == id)
                    .findFirst()
                    .orElse(null);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }

        return camera;
    }

    private Camera withLocalStorage(Camera camera, LocalStorage rootLocalStorage) {
        String cameraStoragePath = Path.of(rootLocalStorage.path(), camera.identity().name()).toString();

        return new Camera(
                camera.identity(),
                camera.connection(),
                camera.frame(),
                new LocalStorage(cameraStoragePath)
        );
    }
}
