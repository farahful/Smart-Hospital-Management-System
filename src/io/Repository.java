package io;

import exception.DuplicateRecordException;
import exception.RecordNotFoundException;
import exception.StorageException;
import model.Identifiable;

import java.util.List;

public interface Repository <T extends Identifiable> {
    void add(T item) throws DuplicateRecordException, StorageException;
    void update(T item) throws RecordNotFoundException, StorageException;
    void delete(String id) throws RecordNotFoundException, StorageException;
    T findById(String id);
    List<T> findAll();
}
