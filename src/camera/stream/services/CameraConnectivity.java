package camera.stream.services;

import camera.Camera;
import camera.stream.read.CameraStreamReader;
import org.opencv.core.Mat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CameraConnectivity implements ICameraConnectivity {
    private final Map<Integer, CameraStreamReader> streamReaders = new ConcurrentHashMap<>();

    @Override
    public void connect(Camera camera) {
        if (camera == null) {
            throw new IllegalArgumentException("Camera must not be null.");
        }

        int cameraId = camera.identity().id();
        CameraStreamReader streamReader = new CameraStreamReader(camera.connection());
        streamReader.start();

        CameraStreamReader previousStreamReader = streamReaders.put(cameraId, streamReader);
        if (previousStreamReader != null) {
            previousStreamReader.stop();
        }
    }

    @Override
    public boolean connected(int id) {
        return streamReaders.containsKey(id);
    }

    @Override
    public void disconnect(int id) {
        CameraStreamReader streamReader = streamReaders.remove(id);
        if (streamReader == null) {
            throw new IllegalArgumentException("Camera stream reader not found for id: " + id);
        }

        streamReader.stop();
    }

    @Override
    public void disconnectAll() {
        for (CameraStreamReader streamReader : streamReaders.values()) {
            if (streamReader == null) {
                throw new IllegalArgumentException("Camera stream reader not found");
            }

            streamReader.stop();
        }

        streamReaders.clear();
    }

    @Override
    public Mat read(int id) {
        CameraStreamReader streamReader = streamReaders.get(id);

        if (streamReader == null) {
            throw new IllegalArgumentException("Camera stream reader not found for id: " + id);
        }

        return streamReader.read();
    }
}
