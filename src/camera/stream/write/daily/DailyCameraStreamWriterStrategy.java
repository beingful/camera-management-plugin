package camera.stream.write.daily;

import camera.stream.write.ICameraStreamWriterStrategy;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DailyCameraStreamWriterStrategy implements ICameraStreamWriterStrategy {
    private LocalDateTime currentBound;

    public DailyCameraStreamWriterStrategy() {
        this.currentBound = LocalDateTime.MIN;
    }

    @Override
    public synchronized boolean refreshWritingSession() {
        LocalDateTime newBound = LocalDate.now().atStartOfDay();

        if (newBound.equals(currentBound)) {
            return false;
        }

        currentBound = newBound;
        return true;
    }
}
