package camera.error;

import camera.threading.IThreadPool;
import camera.threading.ThreadServiceType;
import camera.utils.TtlHashSet;
import camera.validation.ValidationSupport;

public class ErrorQueue {
    private static final long CAMERA_ERROR_TTL_MILLISECONDS = 5000;

    private final TtlHashSet<Integer> cameraErrors;
    private IErrorSubscriber subscriber;
    private IThreadPool threadPool;

    public ErrorQueue() {
        this.cameraErrors = new TtlHashSet<>(CAMERA_ERROR_TTL_MILLISECONDS);
    }

    public synchronized void useThreadPool(IThreadPool threadPool) {
        ValidationSupport.validateRequired("Surveillance error thread pool", threadPool);

        this.threadPool = threadPool;
    }

    public synchronized void subscribe(IErrorSubscriber subscriber) {
        ValidationSupport.validateRequired("Error subscriber", subscriber);

        if (this.subscriber != null) {
            throw new IllegalStateException("Error queue already has a subscriber.");
        }

        this.subscriber = subscriber;
    }

    public void publish(SurveillanceError error) {
        ValidationSupport.validateRequired("Error", error);

        IErrorSubscriber currentSubscriber;
        IThreadPool currentThreadPool;

        synchronized (this) {
            if (subscriber == null) {
                throw new IllegalStateException("Error queue does not have a subscriber.");
            }

            if (threadPool == null) {
                throw new IllegalStateException("Error queue does not have a surveillance error thread pool.");
            }

            currentSubscriber = subscriber;
            currentThreadPool = threadPool;

            if (error.isCameraError && !cameraErrors.add(error.cameraId)) {
                return;
            }
        }

        currentThreadPool.submit(
                ThreadServiceType.SurveillanceError,
                () -> handleError(currentSubscriber, error));
    }

    private void handleError(IErrorSubscriber subscriber, SurveillanceError error) {
        try {
            subscriber.onError(error);
        }
        catch (Throwable ignored) {
        }
    }
}
