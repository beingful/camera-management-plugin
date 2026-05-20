package data;

import java.util.List;

public interface IDataProvider<T> {
    List<T> getAll();

    T getById(int id);
}
