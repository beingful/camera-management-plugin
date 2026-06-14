package camera;

import camera.services.CameraSurveillanceMonitor;

import java.util.concurrent.TimeUnit;

public class CameraSurveillanceWorker {
    private final CameraSurveillanceMonitor cameraSurveillanceMonitor;

    public CameraSurveillanceWorker() {
        CameraSurveillanceServiceProvider serviceProvider =
                new CameraSurveillanceServiceProvider();

        this.cameraSurveillanceMonitor = serviceProvider.getMonitor();
    }

    public void start() {
        cameraSurveillanceMonitor.connect();

        try {
            TimeUnit.MILLISECONDS.sleep(60000);
        } catch (InterruptedException e) {
        }
        finally {
            cameraSurveillanceMonitor.disconnect();
        }
    }

    public void stop() {
        cameraSurveillanceMonitor.disconnect();
    }
}
