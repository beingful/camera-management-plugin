package data.configuration;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;

public class ConfigurationManagerBuilder<T> {
    private final Configuration<T> configuration;
    private Thread fileUpdateWatcherThread;

    public ConfigurationManagerBuilder(Configuration<T> configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("Configuration must not be null.");
        }

        this.configuration = configuration;
    }

    public ConfigurationManagerBuilder<T> withUpdateOnReload() throws IOException {
        WatchService watchService = FileSystems.getDefault().newWatchService();

        configuration.path
                .getParent()
                .register(
                        watchService,
                        StandardWatchEventKinds.ENTRY_MODIFY
                );

        fileUpdateWatcherThread =
                new Thread(() -> {
                    while (true) {
                        try {
                            WatchKey watchKey = watchService.take();

                            for (WatchEvent<?> event : watchKey.pollEvents()) {
                                Path changedFile = (Path)event.context();

                                if (changedFile.equals(configuration.path.getFileName())) {
                                    System.out.println("Configuration updated");

                                    configuration.reload();
                                }
                            }

                            watchKey.reset();
                        }
                        catch (Exception exception) {
                            exception.printStackTrace();
                        }
                    }
                });

        fileUpdateWatcherThread.setDaemon(true);

        return this;
    }

    public ConfigurationManager<T> build() {
        return new ConfigurationManager<T>(configuration, fileUpdateWatcherThread);
    }
}
