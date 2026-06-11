package camera.services;

import camera.connection.CameraConnectivity;
import camera.connection.CameraConnectivityFactory;
import camera.models.Camera;
import camera.recording.CameraRecorder;
import camera.recording.CameraRecorderFactory;
import camera.transport.CameraFrameBus;
import camera.transport.CameraFrameQueue;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;

public class CameraManagerFactory {
    private final CameraConnectivityFactory cameraConnectivityFactory;
    private final CameraRecorderFactory cameraRecorderFactory;

    public CameraManagerFactory(
            CameraConnectivityFactory cameraConnectivityFactory,
            CameraRecorderFactory cameraRecorderFactory) {
        ValidationSupport.validateRequired("Camera connectivity factory", cameraConnectivityFactory);
        ValidationSupport.validateRequired("Camera recorder factory", cameraRecorderFactory);

        this.cameraConnectivityFactory = cameraConnectivityFactory;
        this.cameraRecorderFactory = cameraRecorderFactory;
    }

    public CameraManager create(Camera camera) {
        ValidationSupport.validateRequired("Camera", camera);

        CameraFrameBus<Mat> cameraFrameBus = new CameraFrameBus<>(
                camera.frameSettings.frameIntervalMilliseconds * 2);;

        CameraConnectivity cameraConnectivity = cameraConnectivityFactory.create(
                camera.identity, camera.connection, camera.streamingSettings, cameraFrameBus);

        CameraFrameQueue<Mat> cameraFrameQueue = cameraFrameBus.createQueue();

        CameraRecorder cameraRecorder = cameraRecorderFactory.create(
                camera.identity.name, camera.frameSettings, camera.streamingSettings,
                camera.storageSettings(), cameraFrameQueue);

        return new CameraManager(cameraConnectivity, cameraRecorder);
    }
}
