package camera.stream.write.file;

import org.opencv.videoio.VideoWriter;

public interface IVideoWriterFactory {
    VideoWriter create(VideoWriterContext context);
}
