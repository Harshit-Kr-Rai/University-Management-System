package com.university.repository;

import com.university.exception.DataStorageException;
import com.university.model.Identifiable;
import com.university.util.CsvUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Generic CSV-file backed repository.
 * <ul>
 *   <li>All records are loaded into memory at start-up.</li>
 *   <li>Every mutation rewrites the file via a temp file + move, so a crash mid-write
 *       cannot leave a half-written data file.</li>
 *   <li>If persisting fails, the in-memory change is rolled back.</li>
 * </ul>
 * Subclasses only describe how an entity maps to / from CSV fields.
 */
public abstract class FileRepository<T extends Identifiable> implements Repository<T> {
    private final Path file;
    private final String header;
    private final Map<String, T> store = new LinkedHashMap<>();

    protected FileRepository(Path file, String header) {
        this.file = file;
        this.header = header;
        load();
    }

    protected abstract String[] toFields(T entity);
    protected abstract T fromFields(String[] fields);

    // ---------------- Repository ----------------

    @Override
    public void save(T entity) {
        T previous = store.put(entity.getId(), entity);
        try {
            persist();
        } catch (RuntimeException e) {
            if (previous == null) store.remove(entity.getId()); else store.put(entity.getId(), previous);
            throw e;
        }
    }

    @Override public Optional<T> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<T> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsById(String id) { return store.containsKey(id); }
    @Override public int count() { return store.size(); }

    @Override
    public boolean deleteById(String id) {
        T removed = store.remove(id);
        if (removed == null) return false;
        try {
            persist();
        } catch (RuntimeException e) {
            store.put(id, removed);
            throw e;
        }
        return true;
    }

    // ---------------- file handling ----------------

    private void load() {
        if (!Files.exists(file)) return;
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {          // line 0 is the header
                String line = lines.get(i);
                if (line.trim().isEmpty()) continue;
                try {
                    T entity = fromFields(CsvUtil.split(line));
                    store.put(entity.getId(), entity);
                } catch (RuntimeException e) {
                    throw new DataStorageException(
                            "Corrupt record in " + file.getFileName() + " at line " + (i + 1)
                                    + ": " + e.getMessage(), e);
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Cannot read " + file, e);
        }
    }

    private void persist() {
        try {
            Path abs = file.toAbsolutePath();
            Files.createDirectories(abs.getParent());
            Path tmp = abs.resolveSibling(abs.getFileName() + ".tmp");
            List<String> lines = new ArrayList<>();
            lines.add(header);
            for (T e : store.values()) lines.add(CsvUtil.join(toFields(e)));
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, abs, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, abs, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataStorageException("Cannot write " + file, e);
        }
    }
}
