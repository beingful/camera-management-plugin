package camera.recording.video.file;

import camera.recording.video.VideoSettings;
import camera.recording.video.VideoWriterFactory;
import camera.transport.VideoFileBus;
import camera.recording.video.session.SessionVideoFile;
import camera.recording.video.session.VideoSessionManager;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class VideoFileWriter {
    private final VideoSettings videoFileSettings;
    private final VideoFileBus videoFileBus;
    private final VideoWriterFactory videoWriterFactory;
    private final VideoSessionManager videoSessionManager;

    private VideoWriter videoWriter;
    private SessionVideoFile videoFile;

    public VideoFileWriter(
            VideoSettings videoFileSettings,
            VideoFileBus videoFileBus,
            VideoWriterFactory videoWriterFactory,
            VideoSessionManager videoSessionManager) {
        ValidationSupport.validateRequired("Video file settings", videoFileSettings);
        ValidationSupport.validateRequired("Video file bus", videoFileBus);
        ValidationSupport.validateRequired("Video writer factory", videoWriterFactory);
        ValidationSupport.validateRequired("Video session manager", videoSessionManager);

        this.videoFileSettings = videoFileSettings;
        this.videoFileBus = videoFileBus;
        this.videoWriterFactory = videoWriterFactory;
        this.videoSessionManager = videoSessionManager;
    }

    public synchronized void start() {
        if (videoFile == null) {
            startNewWritingSession();
        }
    }

    public synchronized void stop() {
        if (videoFile != null) {
            completeWritingSession();
        }
    }

    public synchronized void write(Mat mat) {
        if (mat != null && !mat.empty()) {
            if (!videoFile.session.isAlive()) {
                completeWritingSession();
                startNewWritingSession();
            }

            videoWriter.write(mat);
        }
    }

    private void completeWritingSession() {
        if (videoWriter != null) {
            videoWriter.release();
            videoWriter = null;
        }

        videoSessionManager.terminateSession(videoFile.session);

        Path temporaryPathToFile = videoFile.getSessionIdBasedFilePath();
        Path finalPathToFile = videoFile.getSessionDateTimeBasedFilePath();

        try {
            Files.move(temporaryPathToFile, finalPathToFile);

            videoFileBus.publish(finalPathToFile);
        }
        catch (IOException ex) {
            videoFileBus.publish(temporaryPathToFile);
        }

        videoFile = null;
    }

    private void startNewWritingSession() {
        videoFile = new SessionVideoFile(
                videoFileSettings.fileSettings(),
                videoSessionManager.refreshSession());

        VideoSettings videoSettings = new VideoSettings(
                new FileSettings(videoFile.getSessionIdBasedFilePath()),
                videoFileSettings.frameSettings(),
                videoFileSettings.streamingSettings());

        videoWriter = videoWriterFactory.create(videoSettings);
    }
}
