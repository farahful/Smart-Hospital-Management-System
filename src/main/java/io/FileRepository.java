package io;

import exception.DuplicateRecordException;
import exception.RecordNotFoundException;
import exception.StorageException;
import model.Identifiable;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class FileRepository <T extends Identifiable> implements Repository<T> {
    private final String fileName;
    private final FileHandler fileHandler;
    private final Function<String, T> parser;
    private final Map<String, T> items = new LinkedHashMap<>();
    private int skippedLines;

    public FileRepository(String fileName, FileHandler fh, Function<String, T> parser) throws StorageException {
        this.fileName = fileName;
        this.fileHandler = fh;
        this.parser = parser;
        load();
    }

    private void load() throws StorageException {
        List<String> lines;
        try {
            lines = fileHandler.readLines(fileName);
        } catch (StorageException e) {
            if (fileHandler.exists(fileName + ".bak")) {
                fileHandler.restoreBackup(fileName);
                lines = fileHandler.readLines(fileName);
            } else {
                throw e;
            }
        }

        parseLines(lines);
        if(items.isEmpty() && skippedLines > 0 && fileHandler.exists(fileName + ".bak")) {
            fileHandler.restoreBackup(fileName);
            items.clear();
            skippedLines = 0;
            parseLines(fileHandler.readLines(fileName));
        }
    }

    private void parseLines(List<String> lines) {
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            try {
                T item = parser.apply(line);
                if (item == null || item.getId() == null) {
                    skippedLines++;
                } else {
                    items.put(item.getId(), item);
                }
            } catch (RuntimeException e) {
                skippedLines++;
            }
        }
    }

    @Override
    public void add(T item) throws DuplicateRecordException, StorageException {
        if(item == null || item.getId() == null) {
            throw new IllegalArgumentException("Item and its ID cannot be null.");
        }
        String id = item.getId();
        if(items.containsKey(id)) {
            throw new DuplicateRecordException(entityName(), id);
        }
        items.put(id, item);
        try {
            saveAll();
        } catch (StorageException e) {
            items.remove(id);
            throw e;
        }
    }
    
    @Override
    public void update(T item) throws RecordNotFoundException, StorageException {
        if(item == null || item.getId() == null) {
            throw new IllegalArgumentException("Item and its ID cannot be null.");
        }
        String id = item.getId();
        if(!items.containsKey(id)) {
            throw new RecordNotFoundException(entityName(), id);
        }
        T previous = items.put(id, item);
        try {
            saveAll();
        } catch (StorageException e) {
            items.put(id, previous);
            throw e;
        }
    }

    @Override
    public void delete(String id) throws RecordNotFoundException, StorageException {
        if (id == null || !items.containsKey(id)) {
            throw new RecordNotFoundException(entityName(), id);
        }
        T removed = items.remove(id);
        try {
            saveAll();
        } catch (StorageException e) {
            items.put(id, removed);
            throw e;
        }
    }

    @Override
    public T findById(String id) {
        return items.get(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public int getSkippedLines() {
        return skippedLines;
    }

    private void saveAll() throws StorageException {
        List<String> lines = new ArrayList<>();
        for(T item: items.values()) {
            lines.add(item.toCsv());
        }
        fileHandler.writeLines(fileName, lines);
    }

    private String entityName() {
        return fileName.replace(".csv", "");
    }
}