package camera.stream.write;

import camera.stream.write.file.IVideoWriterFactory;

public class CameraStreamWriterFactory implements ICameraStreamWriterFactory {
    private final ICameraStreamWriterStrategy cameraStreamWriterStrategy;
    private final IVideoWriterFactory videoWriterFactory;

    public CameraStreamWriterFactory(
            ICameraStreamWriterStrategy cameraStreamWriterStrategy,
            IVideoWriterFactory videoWriterFactory
    ) {
        if (cameraStreamWriterStrategy == null) {
            throw new IllegalArgumentException("Camera stream writing strategy must not be null.");
        }

        if (videoWriterFactory == null) {
            throw new IllegalArgumentException("Video writer factory must not be null.");
        }

        this.cameraStreamWriterStrategy = cameraStreamWriterStrategy;
        this.videoWriterFactory = videoWriterFactory;
    }

    @Override
    public ICameraStreamWriter create(CameraStreamWriterContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Stream writer context must not be null.");
        }

        return new CameraStreamWriter(context, cameraStreamWriterStrategy, videoWriterFactory);
    }
}
