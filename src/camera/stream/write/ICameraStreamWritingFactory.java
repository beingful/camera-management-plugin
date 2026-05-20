package camera.stream.write;

public interface ICameraStreamWritingFactory {
    ICameraStreamWriter create(CameraStreamWriterContext context);
}
