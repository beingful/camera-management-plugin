package camera.stream.write;

import camera.transport.CameraFrameQueue;
import camera.recording.video.file.VideoFileWriter;
import camera.transport.SharedFrame;
import camera.threading.CameraThreadPool;
import camera.validation.ValidationSupport;

import java.util.concurrent.Future;

public class CameraStreamWriter {
    private final String name;
    private final CameraFrameQueue<SharedFrame> cameraFrameQueue;
    private final VideoFileWriter videoFileWriter;
    private final CameraThreadPool cameraThreadPool;
    private Future<?> recordingTask;

    public CameraStreamWriter(
            String name,
            CameraFrameQueue<SharedFrame> cameraFrameQueue,
            VideoFileWriter videoFileWriter,
            CameraThreadPool cameraThreadPool
    ) {
        ValidationSupport.validateNotBlank("Stream writer name", name);
        ValidationSupport.validateRequired("Camera frame queue", cameraFrameQueue);
        ValidationSupport.validateRequired("Video file writer", videoFileWriter);
        ValidationSupport.validateRequired("Camera thread pool", cameraThreadPool);

        this.name = name;
        this.cameraFrameQueue = cameraFrameQueue;
        this.videoFileWriter = videoFileWriter;
        this.cameraThreadPool = cameraThreadPool;
    }

    public synchronized void start() {
        if (recordingTask == null) {
            videoFileWriter.start();
            recordingTask = cameraThreadPool.submit(name, this::record);
        }
    }

    public synchronized void stop() {
        Future<?> task = recordingTask;
        recordingTask = null;

        if (task != null) {
            task.cancel(true);
        }

        cameraFrameQueue.clear();
        videoFileWriter.stop();
    }

    protected void record() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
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
        }
        catch (Exception _) {
            stop();
        }
    }
}
