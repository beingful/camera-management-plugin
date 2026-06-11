package camera.services;

import camera.models.Camera;
import camera.models.CameraSet;
import camera.validation.ValidationSupport;

import java.util.HashMap;
import java.util.Map;

public class CameraSetManager {
    private final CameraManagerFactory cameraManagerFactory;
    private final Map<Integer, CameraManager> cameraManagers;

    public CameraSetManager(CameraManagerFactory cameraManagerFactory) {
        ValidationSupport.validateRequired("Camera manager factory", cameraManagerFactory);

        this.cameraManagerFactory = cameraManagerFactory;
        this.cameraManagers = new HashMap<>();
    }

    public void connect(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        for (Camera camera : cameraSet.cameras()) {
            int cameraId = camera.identity.id;

            if (!cameraManagers.containsKey(cameraId)) {
                CameraManager cameraManager = cameraManagerFactory.create(camera);
                cameraManagers.put(cameraId, cameraManager);
                cameraManager.tryConnect();
                cameraManager.tryStartRecording();
            }
        }
    }

    public void startRecording(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        for (Camera camera : cameraSet.cameras()) {
            int cameraId = camera.identity.id;

            CameraManager cameraManager = cameraManagers.getOrDefault(cameraId, null);

            if (cameraManager != null) {
                cameraManager.tryStartRecording();
            }
        }
    }

    public void stopRecording(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        for (Camera camera : cameraSet.cameras()) {
            int cameraId = camera.identity.id;

            CameraManager cameraManager = cameraManagers.getOrDefault(cameraId, null);

            if (cameraManager != null) {
                cameraManager.tryStopRecording();
            }
        }
    }

    public void disconnect(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        for (Camera camera : cameraSet.cameras()) {
            int cameraId = camera.identity.id;

            CameraManager cameraManager = cameraManagers.getOrDefault(cameraId, null);

            if (cameraManager != null) {
                cameraManager.tryDisconnect();
                cameraManagers.remove(cameraId);
            }
        }
    }

    public void disconnectAll() {
        for (CameraManager cameraManager : cameraManagers.values()) {
            cameraManager.tryDisconnect();
        }

        cameraManagers.clear();
    }
}
