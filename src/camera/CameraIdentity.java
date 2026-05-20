package camera;

public record CameraIdentity(
        int id,
        String name
) {
    public CameraIdentity {
        if (id <= 0) {
            throw new IllegalArgumentException("camera.Camera id must be greater than zero.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("camera.Camera name must not be blank.");
        }
    }
}
