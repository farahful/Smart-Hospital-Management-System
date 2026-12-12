package io;

import exception.StorageException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String DATA_FOLDER = "data/";

    private Path resolvePath(String fileName) {
        return Paths.get(DATA_FOLDER, fileName);
    }
    public boolean exists(String fileName) {
        return Files.exists(resolvePath(fileName));
    }
    public void ensureDataFolder() throws StorageException {
        try {
            Files.createDirectories(Paths.get(DATA_FOLDER));
        } catch (IOException e) {
            throw new StorageException(DATA_FOLDER, "Could not create data folder", e);
        }
    }

    public List<String> readLines(String fileName) throws StorageException {
        Path path = resolvePath(fileName);
        if(!Files.exists(path)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException(fileName, "Could not read file: " + fileName, e);
        }
    }

    public void writeLines(String fileName, List<String> lines) throws StorageException {
        ensureDataFolder();
        Path target = resolvePath(fileName);
        Path temp = resolvePath(fileName + ".tmp");
        Path backup = resolvePath(fileName + ".bak");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            if(Files.exists(target)) {
                Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
            }
            throw new StorageException(fileName, "Could not save file: " + fileName, e);
        }
    }

    public void appendLine(String fileName, String line) throws StorageException {
        ensureDataFolder();
        Path target = resolvePath(fileName);
        try {
            Files.writeString(
                    target,
                    line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new StorageException(fileName, "Could not append to file: " + fileName, e);
        }
    }

    public void writeText(String path, String text) throws StorageException {
        Path target = Paths.get(path);
        try {
            if(target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.writeString(target, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException(path, "Could not export file to: " + path, e);
        }
    }

    public void restoreBackup(String fileName) throws StorageException {
        Path target = resolvePath(fileName);
        Path backup = resolvePath(fileName + ".bak");
        if (!Files.exists(backup)) {
            throw new StorageException(fileName, "No backup file available for: " + fileName, null);
        }
        try {
            Files.copy(backup, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException(fileName, "Could not restore backup for: " + fileName, e);
        }
    }

}
