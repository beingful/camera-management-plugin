package camera.services;

import camera.models.CameraSet;
import camera.configuration.DataObserver;
import camera.models.Camera;
import camera.snapshot.SnapshotCapturer;
import camera.snapshot.SnapshotDifference;
import camera.validation.ValidationSupport;

import java.io.IOException;

public class CameraSetMonitor implements IMonitor {
    private final DataObserver<CameraSet> cameraSetObserver;
    private final SnapshotCapturer<CameraSet, Camera> snapshotCapturer;
    private final CameraSetManager cameraSetManager;

    public CameraSetMonitor(
            DataObserver<CameraSet> cameraSetObserver,
            SnapshotCapturer<CameraSet, Camera> snapshotCapturer,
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
            SnapshotDifference<Camera> cameraSet = snapshotCapturer.takeSnapshot();

            cameraSetManager.disconnect(new CameraSet(cameraSet.deleted));
            cameraSetManager.disconnect(new CameraSet(cameraSet.updated));
            cameraSetManager.connect(new CameraSet(cameraSet.created));
            cameraSetManager.connect(new CameraSet(cameraSet.updated));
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
