package camera.recording;

import camera.logging.ILogger;
import camera.frame.transport.CameraFrameQueue;
import camera.recording.video.file.VideoFileWriter;
import camera.frame.transport.SharedFrame;
import camera.retry.Retry;
import camera.threading.IThreadPool;
import camera.threading.InLoopTaskExecutor;
import camera.threading.ThreadServiceType;
import camera.validation.ValidationSupport;

public class CameraStreamWriter extends InLoopTaskExecutor {
    private final CameraFrameQueue<SharedFrame> cameraFrameQueue;
    private final VideoFileWriter videoFileWriter;
    private final ILogger logger;

    public CameraStreamWriter(
            CameraFrameQueue<SharedFrame> cameraFrameQueue,
            VideoFileWriter videoFileWriter,
            IThreadPool threadPool,
            ILogger logger,
            Retry retry
    ) {
        super(ThreadServiceType.StreamWriter, threadPool, logger, retry);

        ValidationSupport.validateRequired("Camera frame queue", cameraFrameQueue);
        ValidationSupport.validateRequired("Video file writer", videoFileWriter);
        ValidationSupport.validateRequired("Logger", logger);

        this.cameraFrameQueue = cameraFrameQueue;
        this.videoFileWriter = videoFileWriter;
        this.logger = logger;
    }

    public synchronized void start() {
        if (!executing) {
            logger.info("Starting stream writer.");
            videoFileWriter.start();
            startTask();
        }
    }

    public synchronized void stop() {
        stopTask();
    }

    @Override
    protected void execute() {
        SharedFrame frame = cameraFrameQueue.dequeue();

        if (frame != null) {
            try {
                videoFileWriter.write(frame.mat());
            }
            finally {
                frame.close();
            }
        }
    }

    @Override
    protected void cleanup() {
        cameraFrameQueue.clear();
        videoFileWriter.stop();
    }
}
