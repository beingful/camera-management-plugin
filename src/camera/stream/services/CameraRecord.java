package camera.stream.services;

import camera.Camera;
import camera.stream.write.CameraStreamWriterContext;
import camera.stream.write.CameraStreamWritingFactory;
import camera.stream.write.ICameraStreamWriter;
import camera.stream.write.file.VideoWriterContext;
import org.opencv.core.Mat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class CameraRecord implements ICameraRecord {
    private final CameraStreamWritingFactory cameraStreamWritingFactory;
    private final Map<Integer, ICameraStreamWriter> streamWriters = new ConcurrentHashMap<>();

    public CameraRecord(CameraStreamWritingFactory cameraStreamWritingFactory) {
        if (cameraStreamWritingFactory == null) {
            throw new IllegalArgumentException("Camera stream writing factory must not be null.");
        }

        this.cameraStreamWritingFactory = cameraStreamWritingFactory;
    }

    @Override
    public void start(Camera camera, Supplier<Mat> frameSupplier) {
        if (camera == null) {
            throw new IllegalArgumentException("Camera must not be null.");
        }

        int cameraId = camera.identity().id();

        ICameraStreamWriter streamWriter = cameraStreamWritingFactory.create(new CameraStreamWriterContext(
                new VideoWriterContext(camera.localStorage(), camera.frame()),
                frameSupplier
        ));
        streamWriter.start();

        streamWriters.put(cameraId, streamWriter);
    }

    @Override
    public boolean recording(int id) {
        return streamWriters.containsKey(id);
    }

    @Override
    public void stop(int id) {
        ICameraStreamWriter streamWriter = streamWriters.remove(id);

        if (streamWriter == null) {
            throw new IllegalArgumentException("Camera stream writer not found for id: " + id);
        }

        streamWriter.stop();
    }

    @Override
    public void stopAll() {
        for (ICameraStreamWriter streamWriter : streamWriters.values()) {
            if (streamWriter == null) {
                throw new IllegalArgumentException("Camera stream writer not found");
            }

            streamWriter.stop();
        }

        streamWriters.clear();
    }
}
