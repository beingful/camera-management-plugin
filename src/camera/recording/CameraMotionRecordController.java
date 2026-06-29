package camera.recording;

import camera.motion.detection.CameraMotionDetection;
import camera.logging.ILogger;
import camera.motion.CameraMotionSignalization;
import camera.motion.ICameraMotionController;
import camera.validation.ValidationSupport;

public class CameraMotionRecordController implements ICameraRecordController, ICameraMotionController {
    private final CameraRecordService cameraRecordService;
    private final CameraMotionDetection cameraMotionDetection;
    private final CameraMotionSignalization cameraMotionSignalization;
    private final ILogger logger;
    private boolean isRecording;

    public CameraMotionRecordController(
            CameraRecordService cameraRecordService,
            CameraMotionDetection cameraMotionDetection,
            CameraMotionSignalization cameraMotionSignalization,
            ILogger logger) {
        ValidationSupport.validateRequired("Camera record service", cameraRecordService);
        ValidationSupport.validateRequired("Camera motion detection", cameraMotionDetection);
        ValidationSupport.validateRequired("Camera motion signalization", cameraMotionSignalization);
        ValidationSupport.validateRequired("Logger", logger);

        this.cameraRecordService = cameraRecordService;
        this.cameraMotionDetection = cameraMotionDetection;
        this.cameraMotionSignalization = cameraMotionSignalization;
        this.logger = logger;
        this.cameraMotionSignalization.setMotionController(this);
        this.isRecording = false;
    }

    @Override
    public void start() {
        logger.info("Starting camera motion record controller.");
        cameraMotionDetection.start();
    }

    @Override
    public synchronized void stop() {
        try {
            cameraMotionDetection.stop();
        }
        finally {
            if (isRecording) {
                logger.info("Stopping active camera recording.");
                cameraRecordService.stop();
                isRecording = false;
            }
        }
    }

    @Override
    public synchronized void onMotionStarted() {
        if (!isRecording) {
            logger.info("Motion started; starting recording.");
            cameraRecordService.start();
            isRecording = true;
        }
    }

    @Override
    public synchronized void onMotionStopped() {
        if (isRecording) {
            logger.info("Motion stopped; stopping recording.");
            cameraRecordService.stop();
            isRecording = false;
        }
    }
}
