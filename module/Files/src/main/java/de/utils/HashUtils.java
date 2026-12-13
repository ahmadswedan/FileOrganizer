package de.utils;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

public class HashUtils {

    public static String sha256(Path file)
            throws Exception {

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