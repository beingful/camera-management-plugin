package camera.stream.write.file;

import camera.Frame;

import org.opencv.core.Size;
import org.opencv.videoio.VideoWriter;
import org.opencv.videoio.Videoio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class VideoWriterFactory implements IVideoWriterFactory {
    private final IFileNameFactory fileNameFactory;

    public VideoWriterFactory(IFileNameFactory fileNameFactory) {
        if (fileNameFactory == null) {
            throw new IllegalArgumentException("File name factory must not be null.");
        }

        this.fileNameFactory = fileNameFactory;
    }

    @Override
    public VideoWriter create(VideoWriterContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Video writer context must not be null.");
        }

        Path storagePath = Path.of(context.localStorage().path());

        try {
            Files.createDirectories(storagePath);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create local storage path: " + storagePath, exception);
        }

        Path recordingPath = storagePath.resolve(fileNameFactory.create());
        Frame frame = context.frame();

        int fourcc = VideoWriter.fourcc('M', 'J', 'P', 'G');
        Size frameSize = new Size(frame.width(), frame.height());

        VideoWriter videoWriter = new VideoWriter(
                recordingPath.toString(),
                Videoio.CAP_FFMPEG,
                fourcc,
                frame.rate(),
                frameSize
        );

        if (!videoWriter.isOpened()) {
            throw new IllegalStateException("Could not open video writer: " + recordingPath);
        }

        return videoWriter;
    }
}
