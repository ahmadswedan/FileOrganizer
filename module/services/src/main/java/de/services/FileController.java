package de.services;

import de.properties.FileOrganizerProperties;
import de.utils.DateSorter;
import de.utils.DuplicateFinder;
import de.utils.FolderFlattener;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
public class FileController {

    private final ConcurrentMap<String, AtomicBoolean> filesTasks =
            new ConcurrentHashMap<>();

    private final FileOrganizerProperties properties;

    public FileController(FileOrganizerProperties properties) {
        this.properties = properties;
    }

    @PostMapping("/api/files/start")
    public ResponseEntity<Void> startSorter(
            @RequestParam("taskId") String taskId) {
        filesTasks.put(taskId, new AtomicBoolean(false));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/files/stop")
    public ResponseEntity<Void> stopSorter(
            @RequestParam("taskId") String taskId) {
        AtomicBoolean stopRequested = filesTasks.get(taskId);

        if (stopRequested != null) {
            stopRequested.set(true);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping(
            value = "/api/files/log",
            produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getLog() throws IOException {
        Path logFile = Path.of(properties.getLog().getFile());

        if (!Files.isRegularFile(logFile)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Files.readString(logFile));
    }

    @PostMapping("/api/files/log/clear")
    public ResponseEntity<Void> clearLog() throws IOException {
        Path logFile = Path.of(properties.getLog().getFile());

        if (!Files.isRegularFile(logFile)) {
            return ResponseEntity.notFound().build();
        }

        Files.writeString(
                logFile,
                "",
                StandardOpenOption.TRUNCATE_EXISTING);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/api/files/sorter")
    public ResponseEntity<List<String>> sorter(
            @RequestParam("folderPath") String folderPath,
            @RequestParam("taskId") String taskId,
            @RequestParam("dataFormat") String dataFormat
    ) throws Exception {
        AtomicBoolean stopRequested = filesTasks.get(taskId);

        if (stopRequested == null) {
            return ResponseEntity.badRequest().build();
        }

        try {
            List<String> names = new DateSorter(
                    properties
                            .getSorter()
                            .getMaxFilesPerFolder())
                    .Sorter(
                            Path.of(folderPath),
                            dataFormat,
                            stopRequested::get,
                            properties
                                    .getFileOperations()
                                    .isReplaceExisting());

            return ResponseEntity.ok(names);
        } finally {
            filesTasks.remove(taskId, stopRequested);
        }
    }

    @PostMapping("/api/files/flatten")
    public ResponseEntity<List<String>> flatten(
            @RequestParam("folderPath") String folderPath,
            @RequestParam("taskId") String taskId
    ) throws IOException {
        AtomicBoolean stopRequested = filesTasks.get(taskId);

        if (stopRequested == null) {
            return ResponseEntity.badRequest().build();
        }

        try {
            List<String> names = new FolderFlattener()
                    .flatten(
                            Path.of(folderPath),
                            stopRequested::get);

            return ResponseEntity.ok(names);
        } finally {
            filesTasks.remove(taskId, stopRequested);
        }
    }

    @PostMapping("/api/files/findDuplicates")
    public ResponseEntity<List<String>> findDuplicates(
            @RequestParam("folderPath") String folderPath,
            @RequestParam("taskId") String taskId
    ) {
        AtomicBoolean stopRequested = filesTasks.get(taskId);

        if (stopRequested == null) {
            return ResponseEntity.badRequest().build();
        }

        try {
            List<String> names = new DuplicateFinder()
                    .findDuplicates(
                            Path.of(folderPath),
                            stopRequested::get);

            return ResponseEntity.ok(names);
        } finally {
            filesTasks.remove(taskId, stopRequested);
        }
    }

    @PostMapping("/api/files/deleteDuplicates")
    public ResponseEntity<List<String>> deleteDuplicates(
            @RequestParam("folderPath") String folderPath,
            @RequestParam("taskId") String taskId
    ) {
        AtomicBoolean stopRequested = filesTasks.get(taskId);

        if (stopRequested == null) {
            return ResponseEntity.badRequest().build();
        }

        try {
            DuplicateFinder finder = new DuplicateFinder();

            finder.findDuplicates(
                    Path.of(folderPath),
                    stopRequested::get);

            return ResponseEntity.ok(
                    finder.deleteDuplicates(true));
        } finally {
            filesTasks.remove(taskId, stopRequested);
        }
    }
}