package camera.recording;

import camera.stream.write.CameraStreamWriter;
import camera.validation.ValidationSupport;

public class CameraRecorder {
    private final CameraStreamWriter streamWriter;
    private boolean isRecording;

    public CameraRecorder(CameraStreamWriter cameraStreamWriter) {
        ValidationSupport.validateRequired("Camera stream writer", cameraStreamWriter);

        this.streamWriter = cameraStreamWriter;
        this.isRecording = false;
    }

    public void startRecording() {
        streamWriter.start();
        isRecording = true;
    }

    public boolean isRecording() {
        return isRecording;
    }

    public void stopRecording() {
        streamWriter.stop();
        isRecording = false;
    }
}
