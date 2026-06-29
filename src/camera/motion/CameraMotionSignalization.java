package camera.motion;

import camera.logging.ILogger;
import camera.motion.detection.CameraMotionDetection;
import camera.motion.detection.IMotionDetectionObserver;
import camera.motion.state.MotionState;
import camera.motion.state.MotionStateMachine;
import camera.motion.state.MotionStatus;
import camera.validation.ValidationSupport;

public class CameraMotionSignalization implements IMotionDetectionObserver {
    private final MotionStateMachine motionStateMachine;
    private final ILogger logger;
    private ICameraMotionController motionController;

    public CameraMotionSignalization(
            CameraMotionDetection cameraMotionDetection,
            MotionStateMachine motionStateMachine,
            ILogger logger) {
        ValidationSupport.validateRequired("Camera motion detection", cameraMotionDetection);
        ValidationSupport.validateRequired("Motion state machine", motionStateMachine);
        ValidationSupport.validateRequired("Logger", logger);

        this.motionStateMachine = motionStateMachine;
        this.logger = logger;
        cameraMotionDetection.subscribe(this);
    }

    public void setMotionController(ICameraMotionController motionController) {
        ValidationSupport.validateRequired("Motion controller", motionController);

        this.motionController = motionController;
    }

    @Override
    public void onDetectionResult(boolean motionDetected) {
        MotionState motionState = motionStateMachine.transition(motionDetected);

        if (motionController == null || motionState.status == MotionStatus.Stale) {
            return;
        }

        if (motionState.status == MotionStatus.Started) {
            logger.info("Motion signalization detected started motion.");
            motionController.onMotionStarted();
        }
        else if (motionState.status == MotionStatus.Stopped) {
            logger.info("Motion signalization detected stopped motion.");
            motionController.onMotionStopped();
        }
    }
}
