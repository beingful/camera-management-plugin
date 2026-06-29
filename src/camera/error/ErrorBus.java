package camera.error;

import camera.validation.ValidationSupport;
import camera.threading.IThreadPool;

public class ErrorBus {
    private final ErrorQueue errorQueue;

    public ErrorBus() {
        this.errorQueue = new ErrorQueue();
    }

    public void useSurveillanceErrorThreadPool(IThreadPool threadPool) {
        ValidationSupport.validateRequired("Surveillance error thread pool", threadPool);

        errorQueue.useThreadPool(threadPool);
    }

    public void subscribe(IErrorSubscriber subscriber) {
        ValidationSupport.validateRequired("Error subscriber", subscriber);

        errorQueue.subscribe(subscriber);
    }

    public void publish(SurveillanceError error) {
        ValidationSupport.validateRequired("Error", error);

        errorQueue.publish(error);
    }
}
