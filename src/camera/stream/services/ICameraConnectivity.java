package camera.stream.services;

import camera.Camera;
import org.opencv.core.Mat;

public interface ICameraConnectivity {
    void connect(Camera camera);

    boolean connected(int id);

    void disconnect(int id);

    void disconnectAll();

    Mat read(int id);
}
