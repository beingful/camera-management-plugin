package camera;

import camera.configuration.CameraSetConfiguration;
import camera.configuration.DataObserver;
import camera.connection.CameraConnectivityFactory;
import camera.models.Camera;
import camera.models.CameraSet;
import camera.motion.MotionDetectionConfiguration;
import camera.motion.MotionDetectionSettings;
import camera.recording.CameraRecorderFactory;
import camera.recording.video.VideoWriterFactory;
import camera.transport.VideoFileBus;
import camera.recording.video.session.VideoSessionManager;
import camera.recording.video.session.VideoSessionSettings;
import camera.services.CameraRuntimeFactory;
import camera.services.CameraSetManager;
import camera.services.CameraSurveillanceMonitor;
import camera.snapshot.SnapshotCapturer;
import camera.threading.CameraThreadPool;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class CameraSurveillanceServiceProvider {

    public CameraSurveillanceMonitor getMonitor() {
        CameraThreadPool cameraThreadPool = new CameraThreadPool();

        CameraSetConfiguration cameraSetConfiguration =
                new CameraSetConfiguration();

        DataObserver<CameraSet> cameraSetDataObserver =
                new DataObserver<>(cameraSetConfiguration, cameraThreadPool);

        SnapshotCapturer<CameraSet, Camera> cameraSetSnapshotCapturer =
                new SnapshotCapturer<>(cameraSetConfiguration, CameraSet::cameras);

        CameraSetManager cameraSetManager = getCameraSetManager(cameraThreadPool);

        return new CameraSurveillanceMonitor(
                cameraSetDataObserver, cameraSetSnapshotCapturer, cameraSetManager, cameraThreadPool);
    }

    private CameraSetManager getCameraSetManager(CameraThreadPool cameraThreadPool) {
        CameraConnectivityFactory cameraConnectivityFactory =
                new CameraConnectivityFactory(cameraThreadPool);
        MotionDetectionSettings motionDetectionSettings = getMotionDetectionSettings();

        CameraRecorderFactory cameraRecorderFactory = new CameraRecorderFactory(
                new VideoFileBus(),
                new VideoWriterFactory(),
                new VideoSessionManager(
                        new VideoSessionSettings(1, TimeUnit.HOURS)
                ),
                cameraThreadPool);

        CameraRuntimeFactory cameraRuntimeFactory = new CameraRuntimeFactory(
                cameraConnectivityFactory, cameraRecorderFactory, motionDetectionSettings, cameraThreadPool);

        return new CameraSetManager(cameraRuntimeFactory);
    }

    private MotionDetectionSettings getMotionDetectionSettings() {
        try {
            return new MotionDetectionConfiguration().getConfiguration();
        }
        catch (IOException exception) {
            throw new IllegalStateException("Could not load motion detection configuration.", exception);
        }
    }
}
