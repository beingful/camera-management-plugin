package camera.recording;

import camera.motion.CameraMotionDetector;
import camera.motion.CameraMotionListener;
import camera.stream.write.CameraStreamWriter;
import camera.validation.ValidationSupport;

public class CameraRecorder implements CameraMotionListener {
    private final CameraMotionDetector motionDetector;
    private final CameraStreamWriter streamWriter;
    private boolean isRecording;

    public CameraRecorder(CameraMotionDetector motionDetector, CameraStreamWriter cameraStreamWriter) {
        ValidationSupport.validateRequired("Camera motion detector", motionDetector);
        ValidationSupport.validateRequired("Camera stream writer", cameraStreamWriter);

        this.motionDetector = motionDetector;
        this.streamWriter = cameraStreamWriter;
        this.isRecording = false;
    }

    public void start() {
        motionDetector.setMotionListener(this);
    }

    public void stop() {
        motionDetector.removeMotionListener(this);
        stopRecording();
    }

    @Override
    public void onMotionDetected() {
        if (!isRecording) {
            startRecording();
        }
    }

    @Override
    public void onMotionEnded() {
        if (isRecording) {
            stopRecording();
        }
    }

    private void startRecording() {
        streamWriter.start();
        isRecording = true;
    }

    private void stopRecording() {
        streamWriter.stop();
        isRecording = false;
    }
}
