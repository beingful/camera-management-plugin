package camera.threading;

import camera.error.ErrorBus;
import camera.error.SurveillanceError;
import camera.validation.ValidationSupport;

import java.util.concurrent.Future;

public class ManagedThread {
    private final Future<?> task;
    private final int cameraId;
    private final String name;

    private ManagedThread(Future<?> task, int cameraId, String name) {
        ValidationSupport.validateRequired("Thread task", task);
        ValidationSupport.validateNotBlank("Thread name", name);

        this.task = task;
        this.cameraId = cameraId;
        this.name = name;
    }

    public static ManagedThread submit(
            java.util.concurrent.ExecutorService executor,
            Runnable task,
            int cameraId,
            String name,
            ErrorBus errorBus) {
        ValidationSupport.validateRequired("Executor", executor);
        ValidationSupport.validateRequired("Thread task", task);
        ValidationSupport.validateNotBlank("Thread name", name);
        ValidationSupport.validateRequired("Error bus", errorBus);

        Future<?> future = executor.submit(() -> {
            java.lang.Thread currentThread = java.lang.Thread.currentThread();
            String previousName = currentThread.getName();

            currentThread.setName(name);

            try {
                task.run();
            }
            catch (Throwable throwable) {
                try {
                    errorBus.publish(new SurveillanceError(cameraId, throwable));
                }
                catch (Exception exception) {
                    throwable.addSuppressed(exception);
                }

                throw throwable;
            }
            finally {
                currentThread.setName(previousName);
            }
        });

        return new ManagedThread(future, cameraId, name);
    }

    public void interrupt() {
        task.cancel(true);
    }

    public boolean isInterrupted() {
        return task.isCancelled();
    }

    public boolean isAlive() {
        return !task.isDone();
    }

    public int cameraId() {
        return cameraId;
    }

    public String name() {
        return name;
    }
}
