package camera;

public record LocalStorage(
        String path
) {
    public LocalStorage {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Local storage path must not be blank.");
        }
    }
}
