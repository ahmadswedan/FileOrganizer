package de.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

@Slf4j
public class FolderFlattener {

    public List<String> flatten(Path root, BooleanSupplier stopRequested) throws IOException {
        List<String> flattenedFiles = new ArrayList<>();
        if (!Files.isDirectory(root)) {
            throw new IllegalArgumentException("Invalid folder: " + root);
        }

        try (Stream<Path> files = Files.walk(root)) {
            files.filter(Files::isRegularFile)
                    .filter(file -> !file.getParent().equals(root))
                    .forEach(file -> {
                        if (stopRequested.getAsBoolean()) {
                            return;
                        }
                        try {
                            Path target = root.resolve(file.getFileName());
                            Files.move(file, target);
                            flattenedFiles.add(target.toString());
                        } catch (IOException e) {
                            log.error("Error moving file: {}", file, e);
                        }
                    });
        }

        try (Stream<Path> directories = Files.walk(root)) {
            directories.sorted(Comparator.reverseOrder())
                    .filter(Files::isDirectory)
                    .filter(dir -> !dir.equals(root))
                    .forEach(dir -> {
                        if (stopRequested.getAsBoolean()) {
                            return;
                        }
                        try (Stream<Path> entries = Files.list(dir)) {
                            if (entries.findAny().isEmpty()) {
                                Files.delete(dir);
                            }
                        } catch (IOException e) {
                            log.error("Error deleting folder: {}", dir, e);
                        }
                    });
        }
        return flattenedFiles;
    }
}