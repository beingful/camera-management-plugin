package camera.connection;

import camera.models.Identity;
import camera.models.StreamingSettings;
import camera.stream.read.CameraStreamReader;
import camera.transport.CameraFrameBus;
import camera.models.Connection;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;

public class CameraConnectivityFactory {
    public CameraConnectivity create(
            Identity identity,
            Connection cameraConnection,
            StreamingSettings streamingSettings,
            CameraFrameBus<Mat> cameraFrameBus) {
        ValidationSupport.validateRequired("Camera connection", cameraConnection);
        ValidationSupport.validateRequired("Camera frame bus", cameraFrameBus);

        CameraStreamReader cameraStreamReader = new CameraStreamReader(
                identity.name + "-reader",
                cameraConnection,
                streamingSettings,
                cameraFrameBus);

        return new CameraConnectivity(cameraStreamReader);
    }
}
