package camera.snapshot;

import camera.models.Camera;
import camera.models.CameraSet;
import camera.validation.ValidationSupport;

import java.util.Map;
import java.util.stream.Collectors;

public class CameraSetSnapshot {
    public final Map<Integer, Camera> cameras;

    public CameraSetSnapshot(CameraSet cameraSet) {
        ValidationSupport.validateRequired("Camera set", cameraSet);

        this.cameras = cameraSet.cameras().stream()
                .collect(Collectors.toMap(
                        camera -> camera.identity.id,
                        camera -> camera
                ));
    }
}
