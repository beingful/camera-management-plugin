package camera.transport;

import java.nio.file.Path;

public interface IVideoFileConsumer {
    void consume(Path videoFilePath);
}
