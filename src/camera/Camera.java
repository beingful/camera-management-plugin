package camera;

public record Camera(
        CameraIdentity identity,
        CameraConnection connection,
        Frame frame,
        LocalStorage localStorage
) {
    public Camera {
        if (identity == null) {
            throw new IllegalArgumentException("Camera identity must not be null.");
        }

        if (connection == null) {
            throw new IllegalArgumentException("Camera connection must not be null.");
        }

        if (frame == null) {
            throw new IllegalArgumentException("Frame configuration must not be null.");
        }
    }
}
