package camera.frame.transport;

import camera.validation.ValidationSupport;
import org.opencv.core.Mat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class SharedFrame implements AutoCloseable {
    private final Mat mat;
    private final AtomicInteger references;
    private final AtomicBoolean released;

    public SharedFrame(Mat mat, int references) {
        ValidationSupport.validateRequired("Frame mat", mat);
        ValidationSupport.validateValue(SharedFrameSettings.class, "references", references);

        this.mat = mat;
        this.references = new AtomicInteger(references);
        this.released = new AtomicBoolean(false);
    }

    public Mat mat() {
        if (released.get()) {
            throw new IllegalStateException("Frame has already been released.");
        }

        return mat;
    }

    @Override
    public void close() {
        int remainingReferences = references.decrementAndGet();

        if (remainingReferences == 0 && released.compareAndSet(false, true)) {
            mat.release();
        }

        if (remainingReferences < 0) {
            throw new IllegalStateException("Frame was released too many times.");
        }
    }

    private record SharedFrameSettings(@jakarta.validation.constraints.Positive int references) {
    }
}
