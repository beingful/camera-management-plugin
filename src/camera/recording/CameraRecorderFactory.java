package camera.recording;

import camera.transport.CameraFrameQueue;
import camera.models.FrameSettings;
import camera.models.StorageSettings;
import camera.models.StreamingSettings;
import camera.stream.write.CameraStreamWriter;
import camera.recording.video.VideoSettings;
import camera.recording.video.VideoWriterFactory;
import camera.recording.video.file.FileSettings;
import camera.recording.video.file.VideoFileWriter;
import camera.transport.VideoFileBus;
import camera.recording.video.session.VideoSessionManager;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;

import java.util.UUID;

public class CameraRecorderFactory {
    private final VideoFileBus videoFileBus;
    private final VideoWriterFactory videoWriterFactory;
    private final VideoSessionManager videoSessionManager;

    public CameraRecorderFactory(
            VideoFileBus videoFileBus,
            VideoWriterFactory videoWriterFactory,
            VideoSessionManager videoSessionManager) {
        ValidationSupport.validateRequired("Video file bus", videoFileBus);
        ValidationSupport.validateRequired("Video writer factory", videoWriterFactory);
        ValidationSupport.validateRequired("Video session manager", videoSessionManager);

        this.videoFileBus = videoFileBus;
        this.videoWriterFactory = videoWriterFactory;
        this.videoSessionManager = videoSessionManager;
    }

    public CameraRecorder create(
            String cameraName,
            FrameSettings cameraFrameSettings,
            StreamingSettings cameraStreamingSettings,
            StorageSettings cameraStorageSettings,
            CameraFrameQueue<Mat> cameraFrameQueue) {
        ValidationSupport.validateNotBlank("Camera name", cameraName);
        ValidationSupport.validateRequired("Camera frame settings", cameraFrameSettings);
        ValidationSupport.validateRequired("Camera streaming settings", cameraStreamingSettings);
        ValidationSupport.validateRequired("Camera storage settings", cameraStorageSettings);
        ValidationSupport.validateRequired("Camera frame queue", cameraFrameQueue);

        VideoFileWriter videoFileWriter = createVideoFileWriter(
                cameraFrameSettings, cameraStreamingSettings, cameraStorageSettings);

        CameraStreamWriter cameraStreamWriter =
                new CameraStreamWriter(
                        cameraName + "-writer",
                        cameraFrameQueue,
                        videoFileWriter);

        return new CameraRecorder(cameraStreamWriter);
    }

    public VideoFileWriter createVideoFileWriter(
            FrameSettings cameraFrameSettings,
            StreamingSettings cameraStreamingSettings,
            StorageSettings cameraStorageSettings) {
        VideoSettings videoSettings = new VideoSettings(
                new FileSettings(
                        cameraStorageSettings.directoryPath,
                        UUID.randomUUID().toString(),
                        cameraStorageSettings.fileExtension),
                cameraFrameSettings,
                cameraStreamingSettings);

        return new VideoFileWriter(videoSettings, videoFileBus, videoWriterFactory, videoSessionManager);
    }
}
