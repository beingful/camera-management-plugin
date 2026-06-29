package camera.recording.video.file;

import camera.logging.ILogger;
import camera.recording.video.session.VideoFile;
import camera.recording.video.transport.IVideoFileConsumer;
import camera.recording.video.transport.VideoFileBus;
import camera.validation.ValidationSupport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class VideoFileProcessor implements IVideoFileConsumer {
    private final ILogger logger;

    public VideoFileProcessor(VideoFileBus videoFileBus, ILogger logger) {
        ValidationSupport.validateRequired("Video file bus", videoFileBus);
        ValidationSupport.validateRequired("Logger", logger);

        this.logger = logger;
        videoFileBus.subscribe(this);
    }

    @Override
    public void consume(VideoFile videoFile) {
        ValidationSupport.validateRequired("Video file", videoFile);

        Path temporaryPathToFile = videoFile.getSessionIdBasedFilePath();
        Path finalPathToFile = videoFile.getSessionDateTimeBasedFilePath();

        try {
            Files.move(temporaryPathToFile, finalPathToFile);
            logger.info("Processed completed video file: " + finalPathToFile);
        }
        catch (IOException exception) {
            logger.error("Could not move temporary video file to final path.", exception);
        }
    }
}
