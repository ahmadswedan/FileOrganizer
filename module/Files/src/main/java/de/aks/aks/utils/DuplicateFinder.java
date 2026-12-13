package de.aks.aks.utils;

import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

@Slf4j
public class DuplicateFinder {

    // List to store the paths of duplicate files found during the search
    private List<String> duplicates = new ArrayList<>();

    /**
     * Finds files with matching content by comparing their SHA-256 hashes.
     *
     * @param root The directory tree to search.
     * @param stopRequested Supplies whether the search should stop before processing the next file.
     * @return The paths of files identified as duplicates.
     */
    public List<String> findDuplicates(Path root, BooleanSupplier stopRequested) {
        List<String> duplicateFiles = new ArrayList<>();
        try {

            Map<String, Path> hashes =
                    new HashMap<>();

            List<Path> duplicates =
                    new ArrayList<>();

            try (Stream<Path> paths = Files.walk(root)) {
                paths.filter(Files::isRegularFile)
                        .forEach(file -> {
                            if (stopRequested.getAsBoolean()) {
                                log.info("Duplicate finding process stopped by user.");
                                return;
                            }

                            try {
                                log.debug("Processing file: {}", file.getFileName());
                                String hash = HashUtils.sha256(file);

                                if (hashes.containsKey(hash)) {
                                    duplicates.add(file);
                                } else {
                                    hashes.put(hash, file);
                                }
                            } catch (Exception e) {
                                log.error("Error occurred while processing file: {}", file, e);
                            }
                        });
            }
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

    /**
     * Deletes the duplicates found by the most recent search when deletion is enabled.
     *
     * @param deleteDuplicates Whether the identified duplicate files should be deleted.
     * @return The paths of duplicate files successfully deleted.
     */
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