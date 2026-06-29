package camera.recording.video.transport;

import camera.recording.video.session.VideoFile;
import camera.validation.ValidationSupport;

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

    public void publish(VideoFile videoFile) {
        ValidationSupport.validateRequired("Video file", videoFile);

        videoFileConsumers.forEach(consumer -> consumer.consume(videoFile));
    }
}
