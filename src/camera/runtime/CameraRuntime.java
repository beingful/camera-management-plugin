package camera.runtime;

import camera.connection.ICameraConnectivityController;
import camera.logging.ILogger;
import camera.recording.ICameraRecordController;
import camera.validation.ValidationSupport;

public class CameraRuntime {
    private final ICameraConnectivityController cameraConnectivityController;
    private final ICameraRecordController cameraRecordController;
    private final ILogger logger;

    private boolean running;

    public CameraRuntime(
            ICameraConnectivityController cameraConnectivityController,
            ICameraRecordController cameraRecordController,
            ILogger logger) {
        ValidationSupport.validateRequired("Camera connectivity controller", cameraConnectivityController);
        ValidationSupport.validateRequired("Camera record controller", cameraRecordController);
        ValidationSupport.validateRequired("Logger", logger);

        this.cameraConnectivityController = cameraConnectivityController;
        this.cameraRecordController = cameraRecordController;
        this.logger = logger;
        this.running = false;
    }

    public boolean start() {
        if (running) {
            return false;
        }

        logger.info("Starting camera runtime.");
        cameraConnectivityController.connect();
        cameraRecordController.start();
        running = true;

        return true;
    }

    public boolean stop() {
        if (!running) {
            return false;
        }

        logger.info("Stopping camera runtime.");
        try {
            cameraConnectivityController.disconnect();
        }
        finally {
            cameraRecordController.stop();
            running = false;
        }

        return true;
    }
}
