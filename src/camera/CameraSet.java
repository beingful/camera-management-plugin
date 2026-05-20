package camera;

import java.util.List;

public record CameraSet(
        List<Camera> cameras,
        LocalStorage localStorage
) {
    public CameraSet {
        if (cameras == null) {
            throw new IllegalArgumentException("Cameras must not be null.");
        }

        if (localStorage == null) {
            throw new IllegalArgumentException("Local storage must not be null.");
        }

        cameras = List.copyOf(cameras);
    }
}
