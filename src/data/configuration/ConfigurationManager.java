package data.configuration;

import java.io.IOException;

public class ConfigurationManager<T> implements IConfigurationManager<T> {
    private final Configuration<T> configuration;
    private final Thread fileUpdateWatcherThread;

    public ConfigurationManager(Configuration<T> configuration, Thread fileUpdateWatcherThread) {
        if (configuration == null) {
            throw new IllegalArgumentException("Configuration must not be null.");
        }

        this.configuration = configuration;
        this.fileUpdateWatcherThread = fileUpdateWatcherThread;

        if (this.fileUpdateWatcherThread != null) {
            this.fileUpdateWatcherThread.start();
        }
    }

    @Override
    public T reload() throws IOException {
        return configuration.reload();
    }

    @Override
    public T getConfiguration() throws IOException {
        return configuration.getConfiguration();
    }
}
