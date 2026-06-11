package camera.recording.video;

import camera.validation.ValidationSupport;
import org.opencv.videoio.VideoWriter;

public class VideoWriterFactory {
    public VideoWriter create(VideoSettings settings) {
        ValidationSupport.validateRequired("Video settings", settings);

        String encoding = settings.streamingSettings().encoding;

        int fourcc = VideoWriter.fourcc(
                encoding.charAt(0), encoding.charAt(1),
                encoding.charAt(2), encoding.charAt(3));

        String videoFilePath = settings.fileSettings().filePath.toString();

        VideoWriter videoWriter = new VideoWriter(
                videoFilePath,
                settings.streamingSettings().streamingServiceCode,
                fourcc,
                settings.frameSettings().rate,
                settings.frameSettings().size
        );

        if (!videoWriter.isOpened()) {
            throw new IllegalStateException("Could not open video writer: " + videoFilePath);
        }

        return videoWriter;
    }
}
