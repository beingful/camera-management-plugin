package camera.stream.write;

public interface ICameraStreamWriterFactory {
    ICameraStreamWriter create(CameraStreamWriterContext context);
}
