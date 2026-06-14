package camera.configuration;

import camera.services.IMonitor;
import camera.threading.CameraThreadPool;
import camera.validation.ValidationSupport;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class DataObserver<TData> {
    public final Configuration<TData> configuration;
    private final CameraThreadPool cameraThreadPool;
    private Future<?> fileUpdateWatcherTask;

    public DataObserver(Configuration<TData> configuration, CameraThreadPool cameraThreadPool) {
        ValidationSupport.validateRequired("Configuration", configuration);
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.configuration = configuration;
        this.cameraThreadPool = cameraThreadPool;
    }

    public synchronized void startObserving(IMonitor monitor) throws IOException {
        ValidationSupport.validateRequired("Monitor", monitor);

        if (fileUpdateWatcherTask == null) {
            createFileUpdateWatcher(monitor);
        }
    }

    public synchronized void stopObserving() {
        if (fileUpdateWatcherTask == null) {
            return;
        }

        fileUpdateWatcherTask.cancel(true);

        fileUpdateWatcherTask = null;
    }

    private void createFileUpdateWatcher(IMonitor monitor) throws IOException {
        ValidationSupport.validateRequired("Monitor", monitor);

        if (!Files.isRegularFile(configuration.filePath)) {
            throw new IOException("Configuration file does not exist: " + configuration.filePath);
        }

        fileUpdateWatcherTask = cameraThreadPool.submit("configuration-file-watcher", () -> {
            try {
                FileTime lastModifiedTime = getLastModifiedTime();

                while (!Thread.currentThread().isInterrupted()) {
                    TimeUnit.MILLISECONDS.sleep(500);

                    FileTime currentModifiedTime = getLastModifiedTime();

                    if (!currentModifiedTime.equals(lastModifiedTime)) {
                        lastModifiedTime = currentModifiedTime;
                        configuration.reload();
                        monitor.onDataUpdated();
                    }
                }
            }
            catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            catch (IOException exception) {
                throw new IllegalStateException("Could not observe configuration file: " + configuration.filePath, exception);
            }
        });
    }

    private FileTime getLastModifiedTime() throws IOException {
        return Files.getLastModifiedTime(configuration.filePath);
    }
}
