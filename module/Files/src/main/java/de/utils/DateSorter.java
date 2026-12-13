package de.utils;

import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

@Slf4j
public class DateSorter {

    private final int maxFiles;

    public DateSorter(int maxFiles) {
        if (maxFiles < 1) {
            throw new IllegalArgumentException("maxFiles must be at least 1");
        }
        this.maxFiles = maxFiles;
    }

    private Path findFolder(Path root, String date) throws Exception {
        int index = 1;

        while (true) {
            Path folder = root.resolve(date + "_" + String.format("%02d", index));

            if (!Files.exists(folder)) {
                Files.createDirectories(folder);
                return folder;
            }

            try (Stream<Path> stream = Files.list(folder)) {
                long count = stream.filter(Files::isRegularFile).count();
                if (count < maxFiles) {
                    return folder;
                }
            }

            index++;
        }
    }

    public List<String> Sorter(
            Path root,
            String dataFormat,
            BooleanSupplier stopRequested,
            boolean replaceExisting
    ) throws Exception {
        List<String> names = new ArrayList<>();

        try (Stream<Path> files = Files.list(root)) {
            files.filter(Files::isRegularFile).forEach(file -> {
                if (stopRequested.getAsBoolean()) {
                    return;
                }

                try {
                    LocalDate date = FileDateUtils.getFileDate(file);
                    String folderDate = date.format(
                            DateTimeFormatter.ofPattern(dataFormat)
                    );
                    Path targetFolder = findFolder(root, folderDate);
                    Path target = targetFolder.resolve(file.getFileName());

                    if (replaceExisting) {
                        Files.move(file, target, StandardCopyOption.REPLACE_EXISTING);
                    } else {
                        if (Files.exists(target)) {
                            log.warn("Target file already exists, skipping: {}", target);
                            return;
                        }
                        Files.move(file, target);
                    }

                    names.add(file.getFileName().toString());
                } catch (Exception ex) {
                    log.error("Error occurred while processing file: {}", file, ex);
                }
            });
        }

        log.info("Done.");
        return names;
    }
}