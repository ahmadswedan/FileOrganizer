package de.aks.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "file-organizer")
public class FileOrganizerProperties {

    /**
     * -- GETTER --
     *  Returns the logging configuration.
     * <p>
     *
     * -- SETTER --
     *  Sets the logging configuration.
     *
     @return The logging configuration.
      * @param log The logging configuration.
     */
    private LogProperties log = new LogProperties();
    /**
     * -- GETTER --
     *  Returns the sorter configuration.
     * <p>
     *
     * -- SETTER --
     *  Sets the sorter configuration.
     *
     @return The sorter configuration.
      * @param sorter The sorter configuration.
     */
    private SorterProperties sorter = new SorterProperties();
    /**
     * -- GETTER --
     *  Returns the file operations configuration.
     * <p>
     *
     * -- SETTER --
     *  Sets the file operations configuration.
     *
     @return The file operations configuration.
      * @param fileOperations The file operations configuration.
     */
    private FileOperationsProperties fileOperations =
            new FileOperationsProperties();

    /**
     * Configuration properties for application logging.
     */
    @Setter
    @Getter
    public static class LogProperties {
        /**
         * -- GETTER --
         *  Returns the configured log file path.
         * <p>
         *
         * -- SETTER --
         *  Sets the log file path.
         *
         @return The configured log file path.
          * @param file The log file path.
         */
        private String file = "logs/file-organizer.log";

    }

    /**
     * Configuration properties for file sorting.
     */
    @Setter
    @Getter
    public static class SorterProperties {
        /**
         * -- GETTER --
         *  Returns the maximum number of files allowed in each folder.
         *
         * @return The maximum number of files per folder.
         */
        private int maxFilesPerFolder = 100;

        /**
         * Sets the maximum number of files allowed in each folder.
         *
         * @param maxFilesPerFolder The maximum number of files; must be at least 1.
         * @throws IllegalArgumentException If the value is less than 1.
         */
        public void setMaxFilesPerFolder(int maxFilesPerFolder) {
            if (maxFilesPerFolder < 1) {
                throw new IllegalArgumentException(
                        "maxFilesPerFolder must be at least 1");
            }
            this.maxFilesPerFolder = maxFilesPerFolder;
        }
    }

    /**
     * Configuration properties for file operations.
     */
    @Setter
    @Getter
    public static class FileOperationsProperties {
        /**
         * -- GETTER --
         *  Returns whether existing destination files should be replaced.
         * <p>
         *
         * -- SETTER --
         *  Sets whether existing destination files should be replaced.
         *
         @return {@code true} if existing files should be replaced.
          * @param replaceExisting Whether existing files should be replaced.
         */
        private boolean replaceExisting = true;

    }
}