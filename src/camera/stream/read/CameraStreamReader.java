package camera.stream.read;

import camera.models.Connection;

import camera.models.StreamingSettings;
import camera.transport.CameraFrameBus;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;

public class CameraStreamReader {
    private final String name;
    private final Connection connection;
    private final StreamingSettings streamingSettings;
    private final CameraFrameBus<Mat> cameraFrameBus;

    private volatile boolean reading;
    private Thread readingThread;

    public CameraStreamReader(
            String name,
            Connection connection,
            StreamingSettings streamingSettings,
            CameraFrameBus<Mat> cameraFrameBus) {
        ValidationSupport.validateNotBlank("Stream reader name", name);
        ValidationSupport.validateRequired("Camera connection", connection);
        ValidationSupport.validateRequired("Camera streaming settings", streamingSettings);
        ValidationSupport.validateRequired("Camera frame bus", cameraFrameBus);

        this.name = name;
        this.connection = connection;
        this.streamingSettings = streamingSettings;
        this.cameraFrameBus = cameraFrameBus;
    }

    public synchronized void start() {
        if (readingThread != null) {
            return;
        }

        reading = true;
        readingThread = new Thread(this::read, name);
        readingThread.setDaemon(true);
        readingThread.start();
    }

    public synchronized void stop() {
        Thread thread = readingThread;
        readingThread = null;
        reading = false;

        if (thread != null) {
            thread.interrupt();
        }
    }

    private void read() {
        VideoCapture videoCapture = new VideoCapture(
                connection.url, streamingSettings.streamingServiceCode);

        try {
            while (reading && !Thread.currentThread().isInterrupted()) {
                Mat frame = new Mat();

                if (videoCapture.isOpened() && videoCapture.read(frame)) {
                    cameraFrameBus.publish(frame);
                }
                else {
                    frame.release();
                }
            }
        }
        finally {
            videoCapture.release();
        }
    }
}
