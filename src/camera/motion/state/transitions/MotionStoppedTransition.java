package camera.motion.state.transitions;

import camera.motion.state.MotionState;
import camera.motion.state.MotionStatus;
import camera.motion.state.MotionTransition;
import camera.validation.ValidationSupport;

public class MotionStoppedTransition implements MotionTransition {
    private final int motionEndFrameCount;

    public MotionStoppedTransition(int motionEndFrameCount) {
        if (motionEndFrameCount < 1) {
            throw new IllegalArgumentException("Motion end frame count must be greater than 0.");
        }

        this.motionEndFrameCount = motionEndFrameCount;
    }

    @Override
    public MotionState transition(boolean motionDetected, MotionState currentState) {
        ValidationSupport.validateRequired("Current motion state", currentState);

        if (!motionDetected
                && isRecordingState(currentState)
                && currentState.noMotionFrameCount + 1 >= motionEndFrameCount) {
            return new MotionState(0, MotionStatus.Stopped);
        }

        return null;
    }

    private boolean isRecordingState(MotionState state) {
        return state.status == MotionStatus.Started || state.status == MotionStatus.Stale;
    }
}
