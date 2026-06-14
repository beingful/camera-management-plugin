package camera.services;

import camera.models.CameraSet;
import camera.configuration.DataObserver;
import camera.models.Camera;
import camera.snapshot.SnapshotCapturer;
import camera.snapshot.SnapshotDifference;
import camera.threading.CameraThreadPool;
import camera.validation.ValidationSupport;

import java.io.IOException;

public class CameraSurveillanceMonitor implements IMonitor {
    private final DataObserver<CameraSet> cameraSetObserver;
    private final SnapshotCapturer<CameraSet, Camera> snapshotCapturer;
    private final CameraSetManager cameraSetManager;
    private final CameraThreadPool cameraThreadPool;

    public CameraSurveillanceMonitor(
            DataObserver<CameraSet> cameraSetObserver,
            SnapshotCapturer<CameraSet, Camera> snapshotCapturer,
            CameraSetManager cameraSetManager,
            CameraThreadPool cameraThreadPool) {
        ValidationSupport.validateRequired("Camera set observer", cameraSetObserver);
        ValidationSupport.validateRequired("Snapshot capturer", snapshotCapturer);
        ValidationSupport.validateRequired("Camera set manager", cameraSetManager);
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.cameraSetObserver = cameraSetObserver;
        this.snapshotCapturer = snapshotCapturer;
        this.cameraSetManager = cameraSetManager;
        this.cameraThreadPool = cameraThreadPool;
    }

    public void connect() {
        try {
            renderCameras();
            cameraSetObserver.startObserving(this);
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not start camera set monitor.", exception);
        }
    }

    @Override
    public void onDataUpdated() {
        renderCameras();
    }

    private void renderCameras() {
        try {
            SnapshotDifference<Camera> cameraSet = snapshotCapturer.takeSnapshot();

            cameraThreadPool.resizeForCameraCount(cameraSet.currentCount);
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
        cameraThreadPool.shutdown();
    }
}
