package camera.recording.video.transport;

import camera.recording.video.session.VideoFile;

public interface IVideoFileConsumer {
    void consume(VideoFile videoFile);
}
