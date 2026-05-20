package camera;

public record CameraConnection(
        String url
) {
    public CameraConnection {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("camera.Camera connection url must not be blank.");
        }
    }
}
