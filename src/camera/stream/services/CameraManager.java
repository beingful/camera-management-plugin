package camera.stream.services;

import camera.Camera;

public class CameraManager implements ICameraManager {
    private final ICameraConnectivity cameraConnectivity;
    private final ICameraRecord cameraRecord;

    public CameraManager(ICameraConnectivity cameraConnectivity, ICameraRecord cameraRecord) {
        if (cameraConnectivity == null) {
            throw new IllegalArgumentException("Camera connectivity must not be null.");
        }
        if (cameraRecord == null) {
            throw new IllegalArgumentException("Camera record must not be null.");
        }

        this.cameraConnectivity = cameraConnectivity;
        this.cameraRecord = cameraRecord;
    }

    @Override
    public void connect(Camera camera) {
        int cameraId = camera.identity().id();

        if (!cameraConnectivity.connected(cameraId)) {
            cameraConnectivity.connect(camera);
        }
    }

    @Override
    public void disconnect(int id) {
        if (cameraConnectivity.connected(id)) {
            cameraConnectivity.disconnect(id);
        }
    }

    @Override
    public void disconnectAll() {
        cameraConnectivity.disconnectAll();
    }

    @Override
    public void startRecording(Camera camera) {
        int cameraId = camera.identity().id();

        if (cameraConnectivity.connected(cameraId)) {
            cameraRecord.start(camera, () -> cameraConnectivity.read(cameraId));
        }
    }

    @Override
    public void stopRecording(int id) {
        if (cameraRecord.recording(id)) {
            cameraRecord.stop(id);
        }
    }

    @Override
    public void stopRecordingAll() {
        cameraRecord.stopAll();
    }
}
