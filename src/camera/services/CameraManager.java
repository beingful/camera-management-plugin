package camera.services;

import camera.connection.CameraConnectivity;
import camera.recording.CameraRecorder;
import camera.validation.ValidationSupport;

public class CameraManager {
    private final CameraConnectivity cameraConnectivity;
    private final CameraRecorder cameraRecorder;

    public CameraManager(CameraConnectivity cameraConnectivity, CameraRecorder cameraRecorder) {
        ValidationSupport.validateRequired("Camera connectivity", cameraConnectivity);
        ValidationSupport.validateRequired("Camera recorder", cameraRecorder);

        this.cameraConnectivity = cameraConnectivity;
        this.cameraRecorder = cameraRecorder;
    }

    public boolean tryConnect() {
        boolean actionResult = false;

        if (!cameraConnectivity.isConnected()) {
            cameraConnectivity.connect();
            actionResult = true;
        }

        return actionResult;
    }

    public boolean tryStartRecording() {
        boolean actionResult = false;

        if (cameraConnectivity.isConnected() && !cameraRecorder.isRecording()) {
            cameraRecorder.startRecording();
            actionResult = true;
        }

        return actionResult;
    }

    public boolean tryStopRecording() {
        boolean actionResult = false;

        if (cameraConnectivity.isConnected() && cameraRecorder.isRecording()) {
            cameraRecorder.stopRecording();
            actionResult = true;
        }

        return actionResult;
    }

    public boolean tryDisconnect() {
        boolean actionResult = false;

        if (cameraConnectivity.isConnected()) {
            try {
                tryStopRecording();
            }
            finally {
                cameraConnectivity.disconnect();
            }

            actionResult = true;
        }

        return actionResult;
    }
}
