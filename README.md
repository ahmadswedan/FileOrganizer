# File Organizer

![File Organizer](File_Organizer.png)

File Organizer is a Java and Spring Boot web application for organizing files on your computer. It provides a browser-based interface to sort files by modification date, flatten folder structures, find duplicate files, and view application logs.

## Features

- **Sort files by date** — Move files into folders based on their last-modified date. Choose a format such as `yyyy-MM-dd`, `yyyy-MM`, `yyyy`, `dd-MM-yyyy`, or `yyyyMMdd`. When a date folder reaches 100 files, additional numbered folders are created.
- **Flatten a folder** — Move files from nested subfolders into the selected root folder and remove empty subfolders.
- **Find duplicate files** — Compare file contents using SHA-256 hashes and display duplicate files.
- **Delete duplicates** — Delete duplicates found by the most recent scan, after confirming the deletion prompt.
- **Stop an operation** — Request that an active file operation stop. The current file operation may finish before the stop takes effect.
- **Activity log** — View or clear the application's activity log.

## Requirements

- JDK 27, as configured in the project
- Apache Maven

The application can run on platforms supported by the configured Java version. The included service installation package and scripts are for Windows.

## Build

From the repository root, build the project with Maven:

```bash
mvn clean package
```

The service JAR is created at:

```text
module/services/target/FileOrganizer-services-<version>.jar
```

The Windows distribution ZIP is created under:

```text
module/distribution/target/
```

## GitHub releases

Push a version tag to create a GitHub Release with a Windows distribution ZIP and usage instructions:

```bash
git tag FileOrganizerV1.0.0
git push origin FileOrganizerV1.0.0
```

Replace `1.0.0` with the version you are releasing. Tags such as `1.0.0`, `v1.0.0`, and `FileOrganizerV1.0.0` are supported. The Windows ZIP is named `FileOrganizer-1.0.0-windows.zip`. To publish an existing tag, open **Actions → Create release → Run workflow** and select that tag. The release page is `https://github.com/ahmadswedan/FileOrganizer/releases`; its latest-release shortcut is `https://github.com/ahmadswedan/FileOrganizer/releases/latest`. GitHub also provides source-code ZIP and TAR archives automatically.

## Run the application

After building, start the application from the repository root:

```bash
java -jar module/services/target/FileOrganizer-services-<version>.jar
```

Open the application in your browser:

```text
http://localhost:8080/fileOrganizer/
```

The application uses port `8080` by default and the `/fileOrganizer` context path.

## How to use

1. Start the application and open it in your browser.
2. Enter the full path of the folder you want to process.
3. Choose an operation:
   - **Organize files** to sort files by their last-modified date. Enter a date format first.
   - **Flatten folder structure** to move nested files into the selected folder.
   - **Find duplicates** to scan the folder for files with matching content.
4. Review the results displayed in the page.
5. To delete duplicates, select **Delete duplicates** and confirm the prompt.

Use a test folder first and keep a backup of important files. Flattening moves files into one directory; files with the same name may replace one another. Sorting can also replace a file if a destination already contains a file with the same name.

## License

File Organizer is licensed under the Apache License 2.0. See [LICENSE](LICENSE)
for the full license text and [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)
for third-party components.

## Project structure

```text
FileOrganizer/
├── File_Organizer.png
├── module/
│   ├── Files/          File-processing utilities
│   ├── services/       Spring Boot application, API, and web interface
│   ├── distribution/   Windows distribution package configuration
│   └── pom/            Shared Maven parent configuration
├── winservice/         Windows service files
├── logs/               Application log directory
└── pom.xml             Maven project configuration
```

## Logs

The application log is stored at:

```text
logs/file-organizer.log
```
