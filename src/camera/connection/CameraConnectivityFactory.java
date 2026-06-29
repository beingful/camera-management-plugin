package camera.connection;

import camera.logging.ILogger;
import camera.models.StreamingSettings;
import camera.retry.Retry;
import camera.retry.RetryPolicy;
import camera.retry.RetryWaitStrategy;
import camera.threading.IThreadPool;
import camera.frame.transport.CameraFrameBus;
import camera.models.Connection;
import camera.validation.ValidationSupport;

public class CameraConnectivityFactory {
    public CameraConnectivityFactory() {
    }

    public ICameraConnectivityController create(
            Connection cameraConnection,
            StreamingSettings streamingSettings,
            CameraFrameBus cameraFrameBus,
            IThreadPool threadPool,
            ILogger logger) {
        ValidationSupport.validateRequired("Camera connection", cameraConnection);
        ValidationSupport.validateRequired("Camera frame bus", cameraFrameBus);
        ValidationSupport.validateRequired("Thread pool", threadPool);
        ValidationSupport.validateRequired("Logger", logger);

        CameraStreamReader cameraStreamReader = new CameraStreamReader(
                cameraConnection,
                streamingSettings,
                cameraFrameBus,
                threadPool,
                logger,
                createRetry());

        return new CameraConnectivityController(
                new CameraConnectivityService(cameraStreamReader, logger),
                logger);
    }

    private Retry createRetry() {
        return new Retry(new RetryPolicy(3, RetryWaitStrategy.Lineal, 1000, 30000));
    }
}
