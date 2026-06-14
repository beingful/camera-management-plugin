package camera.services;

import camera.connection.CameraConnectivity;
import camera.motion.CameraMotionDetector;
import camera.recording.CameraRecorder;
import camera.validation.ValidationSupport;

public class CameraRuntime {
    private final CameraConnectivity cameraConnectivity;
    private final CameraMotionDetector cameraMotionDetector;
    private final CameraRecorder cameraRecorder;

    private boolean running;

    public CameraRuntime(
            CameraConnectivity cameraConnectivity,
            CameraMotionDetector cameraMotionDetector,
            CameraRecorder cameraRecorder) {
        ValidationSupport.validateRequired("Camera connectivity", cameraConnectivity);
        ValidationSupport.validateRequired("Camera motion detector", cameraMotionDetector);
        ValidationSupport.validateRequired("Camera recorder", cameraRecorder);

        this.cameraConnectivity = cameraConnectivity;
        this.cameraMotionDetector = cameraMotionDetector;
        this.cameraRecorder = cameraRecorder;
        this.running = false;
    }

    public boolean start() {
        if (running) {
            return false;
        }

        cameraRecorder.start();
        cameraConnectivity.connect();
        cameraMotionDetector.start();
        running = true;

        return true;
    }

    public boolean stop() {
        if (!running) {
            return false;
        }

        try {
            cameraConnectivity.disconnect();
        }
        finally {
            try {
                cameraMotionDetector.stop();
            }
            finally {
                cameraRecorder.stop();
                running = false;
            }
        }

        return true;
    }
}
