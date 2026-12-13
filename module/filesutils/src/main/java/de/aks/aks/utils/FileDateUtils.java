package de.aks.aks.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
public class FileDateUtils {

    /**
     * Gets the last-modified date of a file in the system default time zone.
     *
     * @param file The file whose date should be retrieved.
     * @return The file's last-modified date.
     * @throws IOException If the file attributes cannot be read.
     */
    public static LocalDate getFileDate(Path file)
            throws IOException {
        if(!Files.exists(file)) {
            throw new IOException("File does not exist: " + file);
        }
        log.info("Getting last modified date for file: {}", file.getFileName());
        BasicFileAttributes attr =
                Files.readAttributes(file,
                        BasicFileAttributes.class);
        log.debug("Last modified time for file {}: {}", file.getFileName(), attr.lastModifiedTime());
        return attr.lastModifiedTime()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}