package camera.stream.write;

import camera.stream.write.file.VideoWriterContext;

import org.opencv.core.Mat;

import java.util.function.Supplier;

public record CameraStreamWriterContext(
        VideoWriterContext videoWriterContext,
        Supplier<Mat> frameSupplier
) {
    public CameraStreamWriterContext {
        if (videoWriterContext == null) {
            throw new IllegalArgumentException("Video writer context must not be null.");
        }

        if (frameSupplier == null) {
            throw new IllegalArgumentException("Frame supplier must not be null.");
        }
    }
}
