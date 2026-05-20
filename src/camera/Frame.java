package camera;

public record Frame(
        int rate,
        int width,
        int height
) {
    public Frame {
        if (rate <= 0) {
            throw new IllegalArgumentException("Frame rate must be greater than zero.");
        }

        if (width <= 0) {
            throw new IllegalArgumentException("Frame width must be greater than zero.");
        }

        if (height <= 0) {
            throw new IllegalArgumentException("Frame height must be greater than zero.");
        }
    }
}
