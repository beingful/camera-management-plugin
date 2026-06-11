package camera;

import camera.services.CameraSetMonitor;

import java.util.concurrent.TimeUnit;

public class CameraSurveillanceWorker {
    private final CameraSetMonitor cameraSetMonitor;

    public CameraSurveillanceWorker() {
        CameraSurveillanceServiceProvider serviceProvider =
                new CameraSurveillanceServiceProvider();

        this.cameraSetMonitor = serviceProvider.getMonitor();
    }

    public void start() {
        cameraSetMonitor.connect();

        try {
            TimeUnit.MILLISECONDS.sleep(10000);
        } catch (InterruptedException e) {
        }
        finally {
            cameraSetMonitor.disconnect();
        }
    }

    public void stop() {
        cameraSetMonitor.disconnect();
    }
}
