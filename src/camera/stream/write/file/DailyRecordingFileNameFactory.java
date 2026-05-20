package camera.stream.write.file;

import session.IAppSession;

import java.time.format.DateTimeFormatter;

public class DailyRecordingFileNameFactory extends DateTimeRecordingFileNameFactory {
    public DailyRecordingFileNameFactory(IAppSession session) {
        super(DateTimeFormatter.ofPattern("yyyyMMdd"), session);
    }
}
