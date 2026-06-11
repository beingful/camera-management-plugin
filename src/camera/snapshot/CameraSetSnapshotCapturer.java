package camera.snapshot;

import camera.models.Camera;
import camera.models.CameraSet;
import camera.configuration.Configuration;
import camera.validation.ValidationSupport;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CameraSetSnapshotCapturer {
    private final Configuration<CameraSet> configuration;
    private CameraSetSnapshot currentSnapshot;

    public CameraSetSnapshotCapturer(Configuration<CameraSet> configuration) {
        ValidationSupport.validateRequired("Configuration", configuration);

        this.configuration = configuration;
        this.currentSnapshot = new CameraSetSnapshot(new CameraSet(new ArrayList<>()));
    }

    public CameraSetSnapshotDifference takeSnapshot() throws IOException {
        CameraSet cameraSet = configuration.getConfiguration();
        CameraSetSnapshot latestSnapshot = new CameraSetSnapshot(cameraSet);
        CameraSetSnapshotDifference latestChanges = getSnapshotsDifference(latestSnapshot);

        currentSnapshot = latestSnapshot;

        return latestChanges;
    }

    private CameraSetSnapshotDifference getSnapshotsDifference(CameraSetSnapshot latestSnapshot) {
        List<Camera> camerasToConnect = new ArrayList<>();
        List<Camera> camerasToDisconnect = new ArrayList<>();
        List<Camera> camerasToReconnect = new ArrayList<>();

        for (Camera camera : latestSnapshot.cameras.values()) {
            int cameraId = camera.identity.id;

            if (!currentSnapshot.cameras.containsKey(cameraId)) {
                camerasToConnect.add(camera);
            }
        }

        for (Camera connectedCamera : currentSnapshot.cameras.values()) {
            int connectedCameraId = connectedCamera.identity.id;

            if (!latestSnapshot.cameras.containsKey(connectedCameraId)) {
                camerasToDisconnect.add(connectedCamera);
            }
            else if (!latestSnapshot.cameras.get(connectedCameraId).equals(connectedCamera)) {
                camerasToReconnect.add(connectedCamera);
            }
        }

        return new CameraSetSnapshotDifference(
                new CameraSet(camerasToConnect),
                new CameraSet(camerasToDisconnect),
                new CameraSet(camerasToReconnect));
    }
}
