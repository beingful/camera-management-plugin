package camera.transport;

import camera.validation.ValidationSupport;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class CameraFrameQueue<TFrame> {
    private final BlockingQueue<TFrame> frames;
    private final int timeoutMs;

    public CameraFrameQueue(int timeoutMs) {
        ValidationSupport.validateValue(CameraFrameQueueSettings.class, "timeoutMs", timeoutMs);

        this.frames = new ArrayBlockingQueue<>(1);
        this.timeoutMs = timeoutMs;
    }

    public void enqueue(TFrame frame) {
        try {
            frames.put(frame);
        }
        catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    public TFrame dequeue() {
        TFrame frame = null;

        try {
            frame = frames.poll(timeoutMs, TimeUnit.MILLISECONDS);
        }
        catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }

        return frame;
    }

    private record CameraFrameQueueSettings(@PositiveOrZero int timeoutMs) {
    }
}
