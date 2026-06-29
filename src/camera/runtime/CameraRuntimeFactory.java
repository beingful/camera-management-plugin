package camera.runtime;

import camera.connection.CameraConnectivityFactory;
import camera.connection.ICameraConnectivityController;
import camera.logging.ILogger;
import camera.logging.LoggerFactory;
import camera.models.Camera;
import camera.motion.detection.CameraMotionDetection;
import camera.motion.CameraMotionSignalization;
import camera.motion.detection.MoG2MotionDetection;
import camera.motion.detection.MotionDetectionSettings;
import camera.motion.state.transitions.MotionStaleTransition;
import camera.motion.state.transitions.MotionStartedTransition;
import camera.motion.state.MotionStateMachine;
import camera.motion.state.transitions.MotionStoppedTransition;
import camera.recording.CameraMotionRecordController;
import camera.recording.CameraRecordService;
import camera.recording.CameraRecorderFactory;
import camera.retry.Retry;
import camera.retry.RetryPolicy;
import camera.retry.RetryWaitStrategy;
import camera.threading.IThreadPool;
import camera.threading.ThreadPoolManager;
import camera.frame.transport.CameraFrameBus;
import camera.frame.transport.CameraFrameQueue;
import camera.frame.transport.SharedFrame;
import camera.validation.ValidationSupport;

public class CameraRuntimeFactory {
    private final CameraConnectivityFactory cameraConnectivityFactory;
    private final CameraRecorderFactory cameraRecorderFactory;
    private final MotionDetectionSettings motionDetectionSettings;
    private final ThreadPoolManager threadPoolManager;

    public CameraRuntimeFactory(
            CameraConnectivityFactory cameraConnectivityFactory,
            CameraRecorderFactory cameraRecorderFactory,
            MotionDetectionSettings motionDetectionSettings,
            ThreadPoolManager threadPoolManager) {
        ValidationSupport.validateRequired("Camera connectivity factory", cameraConnectivityFactory);
        ValidationSupport.validateRequired("Camera recorder factory", cameraRecorderFactory);
        ValidationSupport.validateRequired("Motion detection settings", motionDetectionSettings);
        ValidationSupport.validateRequired("Thread pool manager", threadPoolManager);

        this.cameraConnectivityFactory = cameraConnectivityFactory;
        this.cameraRecorderFactory = cameraRecorderFactory;
        this.motionDetectionSettings = motionDetectionSettings;
        this.threadPoolManager = threadPoolManager;
    }

    public CameraRuntime create(Camera camera) {
        ValidationSupport.validateRequired("Camera", camera);

        CameraFrameBus cameraFrameBus = new CameraFrameBus(
                camera.frameSettings.frameIntervalMilliseconds * 2);
        IThreadPool cameraThreadPool = threadPoolManager.cameraThreadPool(camera);
        ILogger logger = LoggerFactory.cameraLogger(CameraRuntimeFactory.class, camera.identity);

        ICameraConnectivityController cameraConnectivityController = cameraConnectivityFactory.create(
                camera.connection, camera.streamingSettings, cameraFrameBus, cameraThreadPool, logger);

        CameraFrameQueue<SharedFrame> cameraFrameQueue = cameraFrameBus.createQueue();
        CameraFrameQueue<SharedFrame> motionDetectionFrameQueue = cameraFrameBus.createQueue();

        CameraRecordService cameraRecordService = cameraRecorderFactory.create(
                camera.frameSettings, camera.streamingSettings,
                camera.storageSettings(), cameraFrameQueue, cameraThreadPool, logger);

        CameraMotionDetection cameraMotionDetection = new CameraMotionDetection(
                motionDetectionFrameQueue,
                new MoG2MotionDetection(motionDetectionSettings),
                cameraThreadPool,
                logger,
                createRetry());

        MotionStateMachine motionStateMachine = new MotionStateMachine();
        motionStateMachine.addTransition(new MotionStartedTransition());
        motionStateMachine.addTransition(new MotionStoppedTransition(motionDetectionSettings.motionEndFrameCount));
        motionStateMachine.addTransition(new MotionStaleTransition());

        CameraMotionSignalization cameraMotionSignalization = new CameraMotionSignalization(
                cameraMotionDetection,
                motionStateMachine,
                logger);

        CameraMotionRecordController cameraMotionRecordController = new CameraMotionRecordController(
                cameraRecordService,
                cameraMotionDetection,
                cameraMotionSignalization,
                logger);

        return new CameraRuntime(
                cameraConnectivityController,
                cameraMotionRecordController,
                logger);
    }

    private Retry createRetry() {
        return new Retry(new RetryPolicy(3, RetryWaitStrategy.Lineal, 1000, 30000));
    }
}
