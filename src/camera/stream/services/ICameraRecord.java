package camera.stream.services;

import camera.Camera;
import org.opencv.core.Mat;

import java.util.function.Supplier;

public interface ICameraRecord {
    void start(Camera camera, Supplier<Mat> frameSupplier);

    boolean recording(int id);

    void stop(int id);

    void stopAll();
}
