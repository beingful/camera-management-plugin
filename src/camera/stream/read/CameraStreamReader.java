package camera.stream.read;

import camera.models.Connection;

import camera.models.StreamingSettings;
import camera.threading.CameraThreadPool;
import camera.transport.CameraFrameBus;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;

import java.util.concurrent.Future;

public class CameraStreamReader {
    private final String name;
    private final Connection connection;
    private final StreamingSettings streamingSettings;
    private final CameraFrameBus cameraFrameBus;
    private final CameraThreadPool cameraThreadPool;

    private volatile boolean reading;
    private Future<?> readingTask;

    public CameraStreamReader(
            String name,
            Connection connection,
            StreamingSettings streamingSettings,
            CameraFrameBus cameraFrameBus,
            CameraThreadPool cameraThreadPool) {
        ValidationSupport.validateNotBlank("Stream reader name", name);
        ValidationSupport.validateRequired("Camera connection", connection);
        ValidationSupport.validateRequired("Camera streaming settings", streamingSettings);
        ValidationSupport.validateRequired("Camera frame bus", cameraFrameBus);
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.name = name;
        this.connection = connection;
        this.streamingSettings = streamingSettings;
        this.cameraFrameBus = cameraFrameBus;
        this.cameraThreadPool = cameraThreadPool;
    }

    public synchronized void start() {
        if (readingTask != null) {
            return;
        }

        reading = true;
        readingTask = cameraThreadPool.submit(name, this::read);
    }

    public synchronized void stop() {
        Future<?> task = readingTask;
        readingTask = null;
        reading = false;

        if (task != null) {
            task.cancel(true);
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
