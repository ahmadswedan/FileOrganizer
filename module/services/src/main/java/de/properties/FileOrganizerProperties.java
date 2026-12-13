package de.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "file-organizer")
public class FileOrganizerProperties {

    private LogProperties log = new LogProperties();
    private SorterProperties sorter = new SorterProperties();
    private FileOperationsProperties fileOperations =
            new FileOperationsProperties();

    public LogProperties getLog() {
        return log;
    }

    public void setLog(LogProperties log) {
        this.log = log;
    }

    public SorterProperties getSorter() {
        return sorter;
    }

    public void setSorter(SorterProperties sorter) {
        this.sorter = sorter;
    }

    public FileOperationsProperties getFileOperations() {
        return fileOperations;
    }

    public void setFileOperations(
            FileOperationsProperties fileOperations) {
        this.fileOperations = fileOperations;
    }

    public static class LogProperties {
        private String file = "logs/file-organizer.log";

        public String getFile() {
            return file;
        }

        public void setFile(String file) {
            this.file = file;
        }
    }

    public static class SorterProperties {
        private int maxFilesPerFolder = 100;

        public int getMaxFilesPerFolder() {
            return maxFilesPerFolder;
        }

        public void setMaxFilesPerFolder(int maxFilesPerFolder) {
            if (maxFilesPerFolder < 1) {
                throw new IllegalArgumentException(
                        "maxFilesPerFolder must be at least 1");
            }
            this.maxFilesPerFolder = maxFilesPerFolder;
        }
    }

    public static class FileOperationsProperties {
        private boolean replaceExisting = true;

        public boolean isReplaceExisting() {
            return replaceExisting;
        }

        public void setReplaceExisting(boolean replaceExisting) {
            this.replaceExisting = replaceExisting;
        }
    }
}