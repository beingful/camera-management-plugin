package camera.stream.write;

import camera.stream.write.file.IVideoWriterFactory;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoWriter;

public class CameraStreamWriter implements ICameraStreamWriter {
    private final CameraStreamWriterContext context;
    private final ICameraStreamWritingStrategy writingStrategy;
    private final IVideoWriterFactory videoWriterFactory;
    private VideoWriter videoWriter;
    private volatile boolean isRecording;
    private Thread recordingThread;

    public CameraStreamWriter(
            CameraStreamWriterContext context,
            ICameraStreamWritingStrategy writingStrategy,
            IVideoWriterFactory videoWriterFactory
    ) {
        if (context == null) {
            throw new IllegalArgumentException("Stream writer context must not be null.");
        }

        if (writingStrategy == null) {
            throw new IllegalArgumentException("Writing strategy must not be null.");
        }

        if (videoWriterFactory == null) {
            throw new IllegalArgumentException("Video writer factory must not be null.");
        }

        this.context = context;
        this.writingStrategy = writingStrategy;
        this.videoWriterFactory = videoWriterFactory;
    }

    @Override
    public void start() {
        if (isRecording) {
            return;
        }

        isRecording = true;
        recordingThread = new Thread(this::record, "camera-stream-writer");
        recordingThread.start();
    }

    @Override
    public void stop() {
        isRecording = false;

        if (recordingThread == null) {
            return;
        }

        recordingThread.interrupt();
        recordingThread = null;
    }

    protected void record() {
        long frameIntervalMillis = 1_000L / context.videoWriterContext().frame().rate();

        try {
            while (isRecording) {
                if (writingStrategy.refreshWritingSession()) {
                    releaseVideoWriter();
                    videoWriter = videoWriterFactory.create(context.videoWriterContext());
                }

                Mat mat = context.frameSupplier().get();

                if (videoWriter != null && mat != null && !mat.empty()) {
                    videoWriter.write(mat);
                }

                try {
                    Thread.sleep(frameIntervalMillis);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        } finally {
            releaseVideoWriter();
        }
    }

    private void releaseVideoWriter() {
        if (videoWriter == null) {
            return;
        }

        videoWriter.release();
        videoWriter = null;
    }
}
