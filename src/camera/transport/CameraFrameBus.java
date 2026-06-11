package camera.transport;

import camera.validation.ValidationSupport;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.ArrayList;
import java.util.List;

public class CameraFrameBus<TFrame> {
    private final List<CameraFrameQueue<TFrame>> frameQueues;
    private final int messagePollingTimeoutMs;

    public CameraFrameBus(int messagePollingTimeoutMs) {
        ValidationSupport.validateValue(CameraFrameBusSettings.class, "messagePollingTimeoutMs", messagePollingTimeoutMs);

        this.messagePollingTimeoutMs = messagePollingTimeoutMs;
        frameQueues = new ArrayList<>();
    }

    public CameraFrameQueue<TFrame> createQueue() {
        CameraFrameQueue<TFrame> queue = new CameraFrameQueue<>(messagePollingTimeoutMs);

        frameQueues.add(queue);

        return queue;
    }

    public void publish(TFrame frame) {
        frameQueues.forEach(queue -> queue.enqueue(frame));
    }

    private record CameraFrameBusSettings(@PositiveOrZero int messagePollingTimeoutMs) {
    }
}
