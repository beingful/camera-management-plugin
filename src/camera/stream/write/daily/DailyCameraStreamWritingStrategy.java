package camera.stream.write.daily;

import camera.stream.write.ICameraStreamWritingStrategy;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DailyCameraStreamWritingStrategy implements ICameraStreamWritingStrategy {
    private LocalDateTime currentBound;

    public DailyCameraStreamWritingStrategy() {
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
