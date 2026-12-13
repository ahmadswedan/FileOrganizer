package de.utils;

import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

@Slf4j
public class DuplicateFinder {

    private List<String> duplicates = new ArrayList<>();

    public List<String> findDuplicates(Path root, BooleanSupplier stopRequested) {
        List<String> duplicateFiles = new ArrayList<>();
        try {

            Map<String, Path> hashes =
                    new HashMap<>();

            List<Path> duplicates =
                    new ArrayList<>();

            Files.walk(root)
                    .filter(Files::isRegularFile)
                    .forEach(file -> {

                        if (stopRequested.getAsBoolean()) {
                            log.info("Duplicate finding process stopped by user.");
                            return;
                        }

                        try {
                            log.debug("Processing file: {}", file.getFileName());
                            String hash =
                                    HashUtils
                                            .sha256(file);

                            if (hashes
                                    .containsKey(hash)) {

                                duplicates.add(file);

                            } else {

                                hashes.put(
                                        hash,
                                        file);
                            }

                        } catch (Exception e) {
                            log.error("Error occurred while processing file: {}", file, e);
                        }
                    });

            if (duplicates.isEmpty()) {
                return duplicateFiles;
            }

            for (Path duplicate : duplicates) {
                duplicateFiles.add(duplicate.toString());
            }
        } catch (Exception e) {
            log.error("Error occurred: {}", e.getMessage(), e);
        }
        this.duplicates = duplicateFiles;
        return duplicateFiles;
    }

    public List<String> deleteDuplicates(boolean deleteDuplicates) {
        List<String> deletedFiles = new ArrayList<>();

        if (deleteDuplicates) {
            for (String duplicate : this.duplicates) {
                try {
                    Files.delete(Path.of(duplicate));
                    deletedFiles.add(duplicate);
                    log.info("Deleted duplicate file: {}", duplicate);
                } catch (Exception e) {
                    log.error("Error occurred while deleting file: {}", duplicate, e);
                }
            }
        }

        return deletedFiles;
    }
}