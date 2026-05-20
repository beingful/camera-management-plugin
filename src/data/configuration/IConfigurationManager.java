package data.configuration;

import java.io.IOException;

public interface IConfigurationManager<T> {
    T reload() throws IOException;

    T getConfiguration() throws IOException;
}
