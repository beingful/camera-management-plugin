package camera.frame.transport;

import camera.validation.ValidationSupport;
import jakarta.validation.constraints.PositiveOrZero;
import org.opencv.core.Mat;

import java.util.ArrayList;
import java.util.List;

public class CameraFrameBus {
    private final List<CameraFrameQueue<SharedFrame>> frameQueues;
    private final int messagePollingTimeoutMs;

    public CameraFrameBus(int messagePollingTimeoutMs) {
        ValidationSupport.validateValue(CameraFrameBusSettings.class, "messagePollingTimeoutMs", messagePollingTimeoutMs);

        this.messagePollingTimeoutMs = messagePollingTimeoutMs;
        frameQueues = new ArrayList<>();
    }

    public synchronized CameraFrameQueue<SharedFrame> createQueue() {
        CameraFrameQueue<SharedFrame> queue = new CameraFrameQueue<>(messagePollingTimeoutMs);

        frameQueues.add(queue);

        return queue;
    }

    public synchronized void publish(Mat frame) {
        ValidationSupport.validateRequired("Camera frame", frame);

        if (frameQueues.isEmpty()) {
            frame.release();
            return;
        }

        SharedFrame sharedFrame = new SharedFrame(frame, frameQueues.size());

        frameQueues.forEach(queue -> queue.enqueue(sharedFrame));
    }

    private record CameraFrameBusSettings(@PositiveOrZero int messagePollingTimeoutMs) {
    }
}
