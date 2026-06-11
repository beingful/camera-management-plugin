package camera.transport;

import camera.validation.ValidationSupport;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class VideoFileBus {
    private final List<IVideoFileConsumer> videoFileConsumers;

    public VideoFileBus() {
        videoFileConsumers = new ArrayList<>();
    }

    public void subscribe(IVideoFileConsumer consumer) {
        ValidationSupport.validateRequired("Video file consumer", consumer);

        videoFileConsumers.add(consumer);
    }

    public void publish(Path path) {
        ValidationSupport.validateRequired("Path", path);

        videoFileConsumers.forEach(consumer -> consumer.consume(path));
    }
}
