package camera.stream.write;

import camera.transport.CameraFrameQueue;
import camera.recording.video.file.VideoFileWriter;
import camera.validation.ValidationSupport;
import org.opencv.core.Mat;

public class CameraStreamWriter {
    private final String name;
    private final CameraFrameQueue<Mat> cameraFrameQueue;
    private final VideoFileWriter videoFileWriter;
    private Thread recordingThread;

    public CameraStreamWriter(
            String name,
            CameraFrameQueue<Mat> cameraFrameQueue,
            VideoFileWriter videoFileWriter
    ) {
        ValidationSupport.validateNotBlank("Stream writer name", name);
        ValidationSupport.validateRequired("Camera frame queue", cameraFrameQueue);
        ValidationSupport.validateRequired("Video file writer", videoFileWriter);

        this.name = name;
        this.cameraFrameQueue = cameraFrameQueue;
        this.videoFileWriter = videoFileWriter;
    }

    public void start() {
        if (recordingThread == null) {
            recordingThread = new Thread(this::record, name);

            videoFileWriter.start();
            recordingThread.start();
        }
    }

    public synchronized void stop() {
        Thread thread = recordingThread;
        recordingThread = null;

        if (thread != null) {
            thread.interrupt();
        }

        videoFileWriter.stop();
    }

    protected void record() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Mat mat = cameraFrameQueue.dequeue();

                if (mat != null) {
                    videoFileWriter.write(mat);
                }
            }
        }
        catch (Exception _) {
            stop();
        }
    }
}
