package session;

import java.util.UUID;

public class AppSession implements IAppSession {
    private final UUID id;

    public AppSession() {
        this.id = UUID.randomUUID();
    }

    @Override
    public UUID id() {
        return id;
    }
}
