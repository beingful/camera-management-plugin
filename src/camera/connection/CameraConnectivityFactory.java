package camera.connection;

import camera.models.Identity;
import camera.models.StreamingSettings;
import camera.stream.read.CameraStreamReader;
import camera.threading.CameraThreadPool;
import camera.transport.CameraFrameBus;
import camera.models.Connection;
import camera.validation.ValidationSupport;

public class CameraConnectivityFactory {
    private final CameraThreadPool cameraThreadPool;

    public CameraConnectivityFactory(CameraThreadPool cameraThreadPool) {
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.cameraThreadPool = cameraThreadPool;
    }

    public CameraConnectivity create(
            Identity identity,
            Connection cameraConnection,
            StreamingSettings streamingSettings,
            CameraFrameBus cameraFrameBus) {
        ValidationSupport.validateRequired("Camera connection", cameraConnection);
        ValidationSupport.validateRequired("Camera frame bus", cameraFrameBus);

        CameraStreamReader cameraStreamReader = new CameraStreamReader(
                identity.name + "-reader",
                cameraConnection,
                streamingSettings,
                cameraFrameBus,
                cameraThreadPool);

        return new CameraConnectivity(cameraStreamReader);
    }
}
