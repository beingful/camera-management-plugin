package camera.threading;

import camera.validation.ValidationSupport;

import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class CameraThreadPool {
    private static final int SYSTEM_THREAD_COUNT = 1;
    private static final int CAMERA_THREAD_COUNT = 3;

    private final ThreadPoolExecutor executor;

    public CameraThreadPool() {
        executor = new ThreadPoolExecutor(
                SYSTEM_THREAD_COUNT,
                SYSTEM_THREAD_COUNT,
                5,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new CameraThreadFactory());
        executor.allowCoreThreadTimeOut(true);
    }

    public synchronized void resizeForCameraCount(int cameraCount) {
        ValidationSupport.validateValue(CameraThreadPoolSettings.class, "cameraCount", cameraCount);

        int threadCount = SYSTEM_THREAD_COUNT + cameraCount * CAMERA_THREAD_COUNT;

        if (threadCount > executor.getMaximumPoolSize()) {
            executor.setMaximumPoolSize(threadCount);
            executor.setCorePoolSize(threadCount);
        }
        else {
            executor.setCorePoolSize(threadCount);
            executor.setMaximumPoolSize(threadCount);
        }
    }

    public Future<?> submit(String taskName, Runnable task) {
        ValidationSupport.validateNotBlank("Thread pool task name", taskName);
        ValidationSupport.validateRequired("Thread pool task", task);

        return executor.submit(() -> {
            Thread thread = Thread.currentThread();
            String previousName = thread.getName();

            thread.setName(taskName);

            try {
                task.run();
            }
            finally {
                thread.setName(previousName);
            }
        });
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    private static class CameraThreadFactory implements ThreadFactory {
        private final AtomicInteger threadNumber = new AtomicInteger();

        @Override
        public Thread newThread(Runnable runnable) {
            return new Thread(runnable, "camera-worker-" + threadNumber.incrementAndGet());
        }
    }

    private record CameraThreadPoolSettings(@jakarta.validation.constraints.PositiveOrZero int cameraCount) {
    }
}
