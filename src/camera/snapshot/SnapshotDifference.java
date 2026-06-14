package camera.snapshot;

import java.util.ArrayList;
import java.util.List;

public class SnapshotDifference<TData extends ICapturable> {
    public final List<TData> created;
    public final List<TData> updated;
    public final List<TData> deleted;

    public SnapshotDifference() {
        this.created = new ArrayList<>();
        this.updated = new ArrayList<>();
        this.deleted = new ArrayList<>();
    }

    public SnapshotDifference(List<TData> created, List<TData> updated, List<TData> deleted) {
        this.created = created;
        this.updated = updated;
        this.deleted = deleted;
    }
}
