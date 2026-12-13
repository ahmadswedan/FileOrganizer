package de.aks.services;

import de.aks.properties.FileOrganizerProperties;
import de.aks.aks.utils.DateSorter;
import de.aks.aks.utils.DuplicateFinder;
import de.aks.aks.utils.FolderFlattener;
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

    /**
     * Tracks stop requests for active file-processing tasks.
     */
    private final ConcurrentMap<String, AtomicBoolean> filesTasks =
            new ConcurrentHashMap<>();

    /**
     * Provides the configured file-operation and logging settings.
     */
    private final FileOrganizerProperties properties;

    /**
     * Creates the file controller with the application configuration.
     *
     * @param properties The application configuration.
     */
    public FileController(FileOrganizerProperties properties) {
        this.properties = properties;
    }

    /**
     * Registers a task so it can be stopped while it is running.
     *
     * @param taskId The unique identifier of the task.
     * @return An empty successful response.
     */
    @PostMapping("/api/files/start")
    public ResponseEntity<Void> startSorter(
            @RequestParam("taskId") String taskId) {
        filesTasks.put(taskId, new AtomicBoolean(false));
        return ResponseEntity.ok().build();
    }

    /**
     * Requests that the task with the given identifier stop processing.
     *
     * @param taskId The unique identifier of the task.
     * @return An empty successful response.
     */
    @PostMapping("/api/files/stop")
    public ResponseEntity<Void> stopSorter(
            @RequestParam("taskId") String taskId) {
        AtomicBoolean stopRequested = filesTasks.get(taskId);

        if (stopRequested != null) {
            stopRequested.set(true);
        }

        return ResponseEntity.ok().build();
    }

    /**
     * Reads the configured application log.
     *
     * @return The log contents, or a not-found response if the log file is absent.
     * @throws IOException If the log file cannot be read.
     */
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

    /**
     * Clears the configured application log.
     *
     * @return An empty successful response, or a not-found response if the log is absent.
     * @throws IOException If the log file cannot be cleared.
     */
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

    /**
     * Sorts files in the requested folder by their file dates.
     *
     * @param folderPath The path to the folder containing files to sort.
     * @param taskId The unique identifier of the registered task.
     * @param dataFormat The date pattern used to create destination folder names.
     * @return The names of files successfully sorted, or a bad-request response for an unknown task.
     * @throws Exception If the sorting operation fails.
     */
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

    /**
     * Moves files from nested folders into the requested root folder.
     *
     * @param folderPath The path to the folder to flatten.
     * @param taskId The unique identifier of the registered task.
     * @return The paths of files successfully moved, or a bad-request response for an unknown task.
     * @throws IOException If the flattening operation fails.
     */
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

    /**
     * Finds duplicate files under the requested folder.
     *
     * @param folderPath The path to the folder to search.
     * @param taskId The unique identifier of the registered task.
     * @return The paths of duplicate files, or a bad-request response for an unknown task.
     */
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

    /**
     * Finds and deletes duplicate files under the requested folder.
     *
     * @param folderPath The path to the folder to search.
     * @param taskId The unique identifier of the registered task.
     * @return The paths of deleted duplicate files, or a bad-request response for an unknown task.
     */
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