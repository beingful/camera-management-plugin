package camera.snapshot;

import camera.models.CameraSet;
import camera.validation.ValidationSupport;

public class CameraSetSnapshotDifference {
    public final CameraSet camerasToConnect;
    public final CameraSet camerasToDisconnect;
    public final CameraSet camerasToReconnect;

    public CameraSetSnapshotDifference(
            CameraSet camerasToConnect,
            CameraSet camerasToDisconnect,
            CameraSet camerasToReconnect) {
        ValidationSupport.validateRequired("Cameras to connect", camerasToConnect);
        ValidationSupport.validateRequired("Cameras to disconnect", camerasToDisconnect);
        ValidationSupport.validateRequired("Cameras to reconnect", camerasToReconnect);

        this.camerasToConnect = camerasToConnect;
        this.camerasToDisconnect = camerasToDisconnect;
        this.camerasToReconnect = camerasToReconnect;
    }
}
