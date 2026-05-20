package camera.stream.write.file;

import camera.Frame;
import camera.LocalStorage;

public record VideoWriterContext(
        LocalStorage localStorage,
        Frame frame
) {
    public VideoWriterContext {
        if (localStorage == null) {
            throw new IllegalArgumentException("Local storage must not be null.");
        }

        if (frame == null) {
            throw new IllegalArgumentException("Frame must not be null.");
        }
    }
}
