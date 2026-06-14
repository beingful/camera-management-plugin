package camera;

import camera.configuration.CameraSetConfiguration;
import camera.configuration.DataObserver;
import camera.connection.CameraConnectivityFactory;
import camera.models.Camera;
import camera.models.CameraSet;
import camera.recording.CameraRecorderFactory;
import camera.recording.video.VideoWriterFactory;
import camera.transport.VideoFileBus;
import camera.recording.video.session.VideoSessionManager;
import camera.recording.video.session.VideoSessionSettings;
import camera.services.CameraManagerFactory;
import camera.services.CameraSetManager;
import camera.services.CameraSetMonitor;
import camera.snapshot.SnapshotCapturer;

import java.util.concurrent.TimeUnit;

public class CameraSurveillanceServiceProvider {

    public CameraSetMonitor getMonitor() {
        CameraSetConfiguration cameraSetConfiguration =
                new CameraSetConfiguration();

        DataObserver<CameraSet> cameraSetDataObserver =
                new DataObserver<>(cameraSetConfiguration);

        SnapshotCapturer<CameraSet, Camera> cameraSetSnapshotCapturer =
                new SnapshotCapturer<>(cameraSetConfiguration, CameraSet::cameras);

        CameraSetManager cameraSetManager = getCameraSetManager();

        return new CameraSetMonitor(
                cameraSetDataObserver, cameraSetSnapshotCapturer, cameraSetManager);
    }

    private CameraSetManager getCameraSetManager() {
        CameraConnectivityFactory cameraConnectivityFactory =
                new CameraConnectivityFactory();

        CameraRecorderFactory cameraRecorderFactory = new CameraRecorderFactory(
                new VideoFileBus(),
                new VideoWriterFactory(),
                new VideoSessionManager(
                        new VideoSessionSettings(1, TimeUnit.HOURS)
                ));

        CameraManagerFactory cameraManagerFactory = new CameraManagerFactory(
                cameraConnectivityFactory, cameraRecorderFactory);

        return new CameraSetManager(cameraManagerFactory);
    }
}
