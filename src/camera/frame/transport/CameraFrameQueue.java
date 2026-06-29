package camera.frame.transport;

import camera.logging.LoggerFactory;
import camera.logging.ILogger;
import camera.validation.ValidationSupport;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class CameraFrameQueue<TFrame> {
    private static final ILogger logger = LoggerFactory.systemLogger(CameraFrameQueue.class);

    private final BlockingQueue<TFrame> frames;
    private final int timeoutMs;

    public CameraFrameQueue(int timeoutMs) {
        ValidationSupport.validateValue(CameraFrameQueueSettings.class, "timeoutMs", timeoutMs);

        this.frames = new ArrayBlockingQueue<>(1);
        this.timeoutMs = timeoutMs;
    }

    public void enqueue(TFrame frame) {
        if (!frames.offer(frame)) {
            close(frames.poll());
            frames.offer(frame);
        }
    }

    public TFrame dequeue() {
        TFrame frame = null;

        try {
            frame = frames.poll(timeoutMs, TimeUnit.MILLISECONDS);
        }
        catch (InterruptedException exception) {
            logger.error("Camera frame queue dequeue was interrupted.", exception);
            Thread.currentThread().interrupt();
        }

        return frame;
    }

    public void clear() {
        TFrame frame;

        while ((frame = frames.poll()) != null) {
            close(frame);
        }
    }

    private void close(TFrame frame) {
        if (frame instanceof AutoCloseable closeable) {
            try {
                closeable.close();
            }
            catch (Exception exception) {
                throw new IllegalStateException("Could not close dropped frame.", exception);
            }
        }
    }

    private record CameraFrameQueueSettings(@PositiveOrZero int timeoutMs) {
    }
}
