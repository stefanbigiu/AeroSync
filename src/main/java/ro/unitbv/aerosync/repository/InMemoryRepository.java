package ro.unitbv.aerosync.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public class InMemoryRepository<T, ID> implements CrudRepository<T, ID> {
    private final Map<ID, T> storage = new HashMap<>();
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        this.idExtractor = Objects.requireNonNull(idExtractor, "Extractorul de ID nu poate fi null.");
    }

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "Entitatea nu poate fi null.");
        ID id = Objects.requireNonNull(idExtractor.apply(entity), "ID-ul extras nu poate fi null.");
        storage.put(id, entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id, "ID-ul căutat nu poate fi null.");
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public boolean deleteById(ID id) {
        Objects.requireNonNull(id, "ID-ul de șters nu poate fi null.");
        return storage.remove(id) != null;
    }

    @Override
    public boolean existsById(ID id) {
        Objects.requireNonNull(id, "ID-ul verificat nu poate fi null.");
        return storage.containsKey(id);
    }
}