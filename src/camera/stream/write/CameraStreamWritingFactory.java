package camera.stream.write;

import camera.stream.write.file.IVideoWriterFactory;

public class CameraStreamWritingFactory implements ICameraStreamWritingFactory {
    private final ICameraStreamWritingStrategy cameraStreamWritingStrategy;
    private final IVideoWriterFactory videoWriterFactory;

    public CameraStreamWritingFactory(
            ICameraStreamWritingStrategy cameraStreamWritingStrategy,
            IVideoWriterFactory videoWriterFactory
    ) {
        if (cameraStreamWritingStrategy == null) {
            throw new IllegalArgumentException("Camera stream writing strategy must not be null.");
        }

        if (videoWriterFactory == null) {
            throw new IllegalArgumentException("Video writer factory must not be null.");
        }

        this.cameraStreamWritingStrategy = cameraStreamWritingStrategy;
        this.videoWriterFactory = videoWriterFactory;
    }

    @Override
    public ICameraStreamWriter create(CameraStreamWriterContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Stream writer context must not be null.");
        }

        return new CameraStreamWriter(context, cameraStreamWritingStrategy, videoWriterFactory);
    }
}
