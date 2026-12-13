package de.aks.aks.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtils {

    /**
     * Calculates the SHA-256 hash of a file.
     *
     * @param file The file to hash.
     * @return The lowercase hexadecimal SHA-256 hash.
     * @throws IOException If the file cannot be read.
     * @throws NoSuchAlgorithmException If the SHA-256 algorithm is unavailable.
     */
    public static String sha256(Path file)
            throws IOException, NoSuchAlgorithmException {
        if (file == null || !Files.exists(file) || !Files.isRegularFile(file)) {
            throw new IOException("Invalid file: " + file);
        }

        MessageDigest digest =
                MessageDigest.getInstance(
                        "SHA-256");

        try (InputStream is =
                     Files.newInputStream(file)) {

            byte[] buffer =
                    new byte[8192];

            int read;

            while ((read =
                    is.read(buffer)) != -1) {

                digest.update(
                        buffer,
                        0,
                        read);
            }
        }

        StringBuilder sb =
                new StringBuilder();

        for (byte b :
                digest.digest()) {

            sb.append(
                    String.format(
                            "%02x",
                            b));
        }

        return sb.toString();
    }
}