package camera.stream.read;

import camera.CameraConnection;

import nu.pattern.OpenCV;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

public class CameraStreamReader implements ICmeraStreamReader {
    static {
        OpenCV.loadLocally();
    }

    private final CameraConnection connection;
    private VideoCapture videoCapture;

    public CameraStreamReader(CameraConnection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Camera connection must not be null.");
        }

        this.connection = connection;
    }

    @Override
    public void start() {
        if (videoCapture != null && videoCapture.isOpened()) {
            return;
        }

        videoCapture = new VideoCapture(connection.url(), Videoio.CAP_GSTREAMER);
    }

    @Override
    public void stop() {
        if (videoCapture == null) {
            return;
        }

        videoCapture.release();
        videoCapture = null;
    }

    @Override
    public Mat read() {
        Mat frame = new Mat();

        if (videoCapture != null && videoCapture.isOpened()) {
            videoCapture.read(frame);
        }

        return frame;
    }
}
