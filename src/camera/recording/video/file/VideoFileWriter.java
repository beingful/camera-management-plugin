package camera.recording.video.file;

import camera.logging.ILogger;
import camera.recording.video.VideoSettings;
import camera.recording.video.VideoWriterFactory;
import camera.recording.video.transport.VideoFileBus;
import camera.recording.video.session.VideoFile;
import camera.recording.video.session.VideoSessionManager;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoWriter;

public class VideoFileWriter {
    private final VideoSettings videoFileSettings;
    private final VideoFileBus videoFileBus;
    private final VideoWriterFactory videoWriterFactory;
    private final VideoSessionManager videoSessionManager;
    private final ILogger logger;

    private VideoWriter videoWriter;
    private VideoFile videoFile;

    public VideoFileWriter(
            VideoSettings videoFileSettings,
            VideoFileBus videoFileBus,
            VideoWriterFactory videoWriterFactory,
            VideoSessionManager videoSessionManager,
            ILogger logger) {
        ValidationSupport.validateRequired("Video file settings", videoFileSettings);
        ValidationSupport.validateRequired("Video file bus", videoFileBus);
        ValidationSupport.validateRequired("Video writer factory", videoWriterFactory);
        ValidationSupport.validateRequired("Video session manager", videoSessionManager);
        ValidationSupport.validateRequired("Logger", logger);

        this.videoFileSettings = videoFileSettings;
        this.videoFileBus = videoFileBus;
        this.videoWriterFactory = videoWriterFactory;
        this.videoSessionManager = videoSessionManager;
        this.logger = logger;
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
        logger.info("Completing video writing session.");

        if (videoWriter != null) {
            videoWriter.release();
            videoWriter = null;
        }

        videoSessionManager.terminateSession(videoFile.session);

        logger.info("Publishing completed video file.");
        videoFileBus.publish(videoFile);

        videoFile = null;
    }

    private void startNewWritingSession() {
        logger.info("Starting new video writing session.");

        videoFile = new VideoFile(
                videoFileSettings.fileSettings(),
                videoSessionManager.refreshSession());

        VideoSettings videoSettings = new VideoSettings(
                new FileSettings(videoFile.getSessionIdBasedFilePath()),
                videoFileSettings.frameSettings(),
                videoFileSettings.streamingSettings());

        videoWriter = videoWriterFactory.create(videoSettings);
    }
}
