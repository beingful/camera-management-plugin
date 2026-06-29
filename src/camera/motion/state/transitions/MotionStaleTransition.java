package camera.motion.state.transitions;

import camera.motion.state.MotionState;
import camera.motion.state.MotionStatus;
import camera.motion.state.MotionTransition;
import camera.validation.ValidationSupport;

public class MotionStaleTransition implements MotionTransition {
    @Override
    public MotionState transition(boolean motionDetected, MotionState currentState) {
        ValidationSupport.validateRequired("Current motion state", currentState);

        if (motionDetected && isRecordingState(currentState)) {
            return new MotionState(0, MotionStatus.Stale);
        }

        if (!motionDetected && isRecordingState(currentState)) {
            return new MotionState(currentState.noMotionFrameCount + 1, MotionStatus.Stale);
        }

        return null;
    }

    private boolean isRecordingState(MotionState state) {
        return state.status == MotionStatus.Started || state.status == MotionStatus.Stale;
    }
}
