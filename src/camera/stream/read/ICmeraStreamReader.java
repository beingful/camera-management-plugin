package camera.stream.read;

import org.opencv.core.Mat;

public interface ICmeraStreamReader {
    void start();

    void stop();

    Mat read();
}
