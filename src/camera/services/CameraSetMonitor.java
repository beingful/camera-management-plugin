package camera.services;

import camera.models.CameraSet;
import camera.configuration.DataObserver;
import camera.snapshot.CameraSetSnapshotCapturer;
import camera.snapshot.CameraSetSnapshotDifference;
import camera.validation.ValidationSupport;

import java.io.IOException;

public class CameraSetMonitor implements IMonitor {
    private final DataObserver<CameraSet> cameraSetObserver;
    private final CameraSetSnapshotCapturer snapshotCapturer;
    private final CameraSetManager cameraSetManager;

    public CameraSetMonitor(
            DataObserver<CameraSet> cameraSetObserver,
            CameraSetSnapshotCapturer snapshotCapturer,
            CameraSetManager cameraSetManager) {
        ValidationSupport.validateRequired("Camera set observer", cameraSetObserver);
        ValidationSupport.validateRequired("Snapshot capturer", snapshotCapturer);
        ValidationSupport.validateRequired("Camera set manager", cameraSetManager);

        this.cameraSetObserver = cameraSetObserver;
        this.snapshotCapturer = snapshotCapturer;
        this.cameraSetManager = cameraSetManager;
    }

    public void connect() {
        try {
            onDataUpdated();
            cameraSetObserver.startObserving(this);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not start camera set monitor.", exception);
        }
    }

    @Override
    public void onDataUpdated() {
        try {
            CameraSetSnapshotDifference cameraSet = snapshotCapturer.takeSnapshot();

            cameraSetManager.disconnect(cameraSet.camerasToDisconnect);
            cameraSetManager.disconnect(cameraSet.camerasToReconnect);
            cameraSetManager.connect(cameraSet.camerasToConnect);
            cameraSetManager.connect(cameraSet.camerasToReconnect);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not update camera set monitor.", exception);
        }
    }

    public void disconnect() {
        cameraSetObserver.stopObserving();

        cameraSetManager.disconnectAll();
    }
}
