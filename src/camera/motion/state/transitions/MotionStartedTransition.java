package camera.motion.state.transitions;

import camera.motion.state.MotionState;
import camera.motion.state.MotionStatus;
import camera.motion.state.MotionTransition;
import camera.validation.ValidationSupport;

public class MotionStartedTransition implements MotionTransition {
    @Override
    public MotionState transition(boolean motionDetected, MotionState currentState) {
        ValidationSupport.validateRequired("Current motion state", currentState);

        if (motionDetected && currentState.status == MotionStatus.Stopped) {
            return new MotionState(0, MotionStatus.Started);
        }

        return null;
    }
}
