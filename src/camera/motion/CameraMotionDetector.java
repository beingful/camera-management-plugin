package camera.motion;

import camera.transport.CameraFrameQueue;
import camera.transport.SharedFrame;
import camera.threading.CameraThreadPool;
import camera.validation.ValidationSupport;

import java.util.concurrent.Future;

public class CameraMotionDetector {
    private final String name;
    private final CameraFrameQueue<SharedFrame> frameQueue;
    private final MoG2MotionDetection motionDetection;
    private final MotionDetectionSettings settings;
    private final CameraThreadPool cameraThreadPool;

    private CameraMotionListener motionListener;
    private Future<?> detectionTask;
    private volatile boolean detecting;

    public CameraMotionDetector(
            String name,
            CameraFrameQueue<SharedFrame> frameQueue,
            MoG2MotionDetection motionDetection,
            MotionDetectionSettings settings,
            CameraThreadPool cameraThreadPool) {
        ValidationSupport.validateNotBlank("Motion detector name", name);
        ValidationSupport.validateRequired("Motion detection frame queue", frameQueue);
        ValidationSupport.validateRequired("MOG2 motion detection", motionDetection);
        ValidationSupport.validateRequired("Motion detection settings", settings);
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.name = name;
        this.frameQueue = frameQueue;
        this.motionDetection = motionDetection;
        this.settings = settings;
        this.cameraThreadPool = cameraThreadPool;
    }

    public synchronized void setMotionListener(CameraMotionListener motionListener) {
        ValidationSupport.validateRequired("Motion listener", motionListener);

        this.motionListener = motionListener;
    }

    public synchronized void removeMotionListener(CameraMotionListener motionListener) {
        if (this.motionListener == motionListener) {
            this.motionListener = null;
        }
    }

    public synchronized void start() {
        if (detectionTask != null) {
            return;
        }

        detecting = true;
        detectionTask = cameraThreadPool.submit(name, this::detect);
    }

    public synchronized void stop() {
        Future<?> task = detectionTask;
        detectionTask = null;
        detecting = false;

        if (task != null) {
            task.cancel(true);
        }

        frameQueue.clear();
        notifyMotionEnded();
    }

    private void detect() {
        boolean motionActive = false;
        int noMotionFrames = 0;

        try {
            while (detecting && !Thread.currentThread().isInterrupted()) {
                SharedFrame frame = frameQueue.dequeue();

                if (frame == null) {
                    continue;
                }

                boolean motionDetected;

                try {
                    motionDetected = motionDetection.detect(frame.mat());
                }
                finally {
                    frame.close();
                }

                if (motionDetected) {
                    noMotionFrames = 0;

                    if (!motionActive) {
                        motionActive = true;
                        notifyMotionDetected();
                    }
                }
                else if (motionActive) {
                    noMotionFrames++;

                    if (noMotionFrames >= settings.motionEndFrameCount) {
                        motionActive = false;
                        noMotionFrames = 0;
                        notifyMotionEnded();
                    }
                }
            }
        }
        finally {
            motionDetection.release();
        }
    }

    private void notifyMotionDetected() {
        CameraMotionListener listener = motionListener;

        if (listener != null) {
            listener.onMotionDetected();
        }
    }

    private void notifyMotionEnded() {
        CameraMotionListener listener = motionListener;

        if (listener != null) {
            listener.onMotionEnded();
        }
    }
}
