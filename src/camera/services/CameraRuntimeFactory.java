package camera.services;

import camera.connection.CameraConnectivity;
import camera.connection.CameraConnectivityFactory;
import camera.models.Camera;
import camera.motion.CameraMotionDetector;
import camera.motion.MoG2MotionDetection;
import camera.motion.MotionDetectionSettings;
import camera.recording.CameraRecorder;
import camera.recording.CameraRecorderFactory;
import camera.threading.CameraThreadPool;
import camera.transport.CameraFrameBus;
import camera.transport.CameraFrameQueue;
import camera.transport.SharedFrame;
import camera.validation.ValidationSupport;

public class CameraRuntimeFactory {
    private final CameraConnectivityFactory cameraConnectivityFactory;
    private final CameraRecorderFactory cameraRecorderFactory;
    private final MotionDetectionSettings motionDetectionSettings;
    private final CameraThreadPool cameraThreadPool;

    public CameraRuntimeFactory(
            CameraConnectivityFactory cameraConnectivityFactory,
            CameraRecorderFactory cameraRecorderFactory,
            MotionDetectionSettings motionDetectionSettings,
            CameraThreadPool cameraThreadPool) {
        ValidationSupport.validateRequired("Camera connectivity factory", cameraConnectivityFactory);
        ValidationSupport.validateRequired("Camera recorder factory", cameraRecorderFactory);
        ValidationSupport.validateRequired("Motion detection settings", motionDetectionSettings);
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.cameraConnectivityFactory = cameraConnectivityFactory;
        this.cameraRecorderFactory = cameraRecorderFactory;
        this.motionDetectionSettings = motionDetectionSettings;
        this.cameraThreadPool = cameraThreadPool;
    }

    public CameraRuntime create(Camera camera) {
        ValidationSupport.validateRequired("Camera", camera);

        CameraFrameBus cameraFrameBus = new CameraFrameBus(
                camera.frameSettings.frameIntervalMilliseconds * 2);

        CameraConnectivity cameraConnectivity = cameraConnectivityFactory.create(
                camera.identity, camera.connection, camera.streamingSettings, cameraFrameBus);

        CameraFrameQueue<SharedFrame> cameraFrameQueue = cameraFrameBus.createQueue();
        CameraFrameQueue<SharedFrame> motionDetectionFrameQueue = cameraFrameBus.createQueue();

        CameraMotionDetector cameraMotionDetector = new CameraMotionDetector(
                camera.identity.name + "-motion-detector",
                motionDetectionFrameQueue,
                new MoG2MotionDetection(motionDetectionSettings),
                motionDetectionSettings,
                cameraThreadPool);

        CameraRecorder cameraRecorder = cameraRecorderFactory.create(
                camera.identity.name, camera.frameSettings, camera.streamingSettings,
                camera.storageSettings(), cameraFrameQueue, cameraMotionDetector);

        return new CameraRuntime(
                cameraConnectivity,
                cameraMotionDetector,
                cameraRecorder);
    }
}
