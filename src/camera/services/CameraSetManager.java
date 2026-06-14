package camera.services;

import camera.models.Camera;
import camera.models.CameraSet;
import camera.validation.ValidationSupport;

import java.util.HashMap;
import java.util.Map;

public class CameraSetManager {
    private final CameraRuntimeFactory cameraRuntimeFactory;
    private final Map<Integer, CameraRuntime> cameraRuntimes;

    public CameraSetManager(CameraRuntimeFactory cameraRuntimeFactory) {
        ValidationSupport.validateRequired("Camera runtime factory", cameraRuntimeFactory);

        this.cameraRuntimeFactory = cameraRuntimeFactory;
        this.cameraRuntimes = new HashMap<>();
    }

    public void connect(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        for (Camera camera : cameraSet.cameras()) {
            int cameraId = camera.identity.id;

            if (!cameraRuntimes.containsKey(cameraId)) {
                CameraRuntime cameraRuntime = cameraRuntimeFactory.create(camera);
                cameraRuntimes.put(cameraId, cameraRuntime);
                cameraRuntime.start();
            }
        }
    }

    public void disconnect(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        for (Camera camera : cameraSet.cameras()) {
            int cameraId = camera.identity.id;

            CameraRuntime cameraRuntime = cameraRuntimes.getOrDefault(cameraId, null);

            if (cameraRuntime != null) {
                cameraRuntime.stop();
                cameraRuntimes.remove(cameraId);
            }
        }
    }

    public void disconnectAll() {
        for (CameraRuntime cameraRuntime : cameraRuntimes.values()) {
            cameraRuntime.stop();
        }

        cameraRuntimes.clear();
    }
}
