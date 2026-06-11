package camera.connection;

import camera.stream.read.CameraStreamReader;
import camera.validation.ValidationSupport;

public class CameraConnectivity {
    private final CameraStreamReader streamReader;
    private boolean isConnected;

    public CameraConnectivity(CameraStreamReader streamReader) {
        ValidationSupport.validateRequired("Stream reader", streamReader);

        this.streamReader = streamReader;
        this.isConnected = false;
    }

    public void connect() {
        streamReader.start();
        isConnected = true;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void disconnect() {
        streamReader.stop();
        isConnected = false;
    }
}
