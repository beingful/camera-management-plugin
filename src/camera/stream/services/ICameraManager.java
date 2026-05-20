package camera.stream.services;

import camera.Camera;

public interface ICameraManager {
    void connect(Camera camera);

    void disconnect(int id);

    void disconnectAll();

    void startRecording(Camera camera);

    void stopRecording(int id);

    void stopRecordingAll();
}
