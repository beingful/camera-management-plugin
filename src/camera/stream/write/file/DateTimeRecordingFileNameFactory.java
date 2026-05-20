package camera.stream.write.file;

import session.IAppSession;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class DateTimeRecordingFileNameFactory implements IFileNameFactory {
    private final DateTimeFormatter formatter;
    private final IAppSession session;

    public DateTimeRecordingFileNameFactory(DateTimeFormatter formatter, IAppSession session) {
        if (formatter == null) {
            throw new IllegalArgumentException("Formatter must not be null.");
        }
        if (session == null) {
            throw new IllegalArgumentException("Session must not be null.");
        }

        this.formatter = formatter;
        this.session = session;
    }

    @Override
    public String create() {
        ArrayList<String> parameters = new ArrayList<>();

        parameters.add("recording");
        parameters.add(LocalDateTime.now().format(formatter));
        parameters.add(session.id().toString());

        return new FileNameBuilder("-", "avi")
                .build(parameters);
    }
}
