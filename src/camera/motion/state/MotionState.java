package camera.motion.state;

import camera.validation.ValidationSupport;

public class MotionState {
    public final int noMotionFrameCount;
    public final MotionStatus status;

    public MotionState(int noMotionFrameCount, MotionStatus status) {
        ValidationSupport.validateRequired("Motion status", status);

        if (noMotionFrameCount < 0) {
            throw new IllegalArgumentException("No motion frame count must be greater than or equal to 0.");
        }

        this.noMotionFrameCount = noMotionFrameCount;
        this.status = status;
    }
}
