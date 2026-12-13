package de.utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDate;
import java.time.ZoneId;

public class FileDateUtils {

    public static LocalDate getFileDate(Path file)
            throws Exception {

        BasicFileAttributes attr =
                Files.readAttributes(file,
                        BasicFileAttributes.class);

        return attr.lastModifiedTime()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }
}