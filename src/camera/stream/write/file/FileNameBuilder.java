package camera.stream.write.file;

import java.util.ArrayList;

public class FileNameBuilder {
    private final String separator;
    private final String format;

    public FileNameBuilder(String separator, String format) {
        if (separator == null) {
            throw new IllegalArgumentException("Separator must not be null.");
        }

        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("Format must not be blank.");
        }

        this.separator = separator;
        this.format = format;
    }

    public String build(ArrayList<String> parameters) {
        if (parameters == null) {
            throw new IllegalArgumentException("Parameters must not be null.");
        }

        return String.join(separator, parameters) + "." + format;
    }
}
