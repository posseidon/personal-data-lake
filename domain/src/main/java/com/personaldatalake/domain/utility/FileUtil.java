package com.personaldatalake.domain.utility;

import org.apache.commons.codec.digest.DigestUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public class FileUtil {

    /**
     * Calculates the SHA-256 hash of a file.
     *
     * @param file the file to hash
     * @return the SHA-256 hash as a hexadecimal string
     * @throws IOException if an I/O error occurs reading from the file
     */
    public static String calculateFileSha256(File file) throws IOException {
        try (InputStream inputStream = new FileInputStream(file)) {
            return DigestUtils.sha256Hex(inputStream);
        }
    }

    /**
     * Calculates the SHA-256 hash of a file.
     *
     * @param filePath the path to the file to hash
     * @return the SHA-256 hash as a hexadecimal string
     * @throws IOException if an I/O error occurs reading from the file
     */
    public static String calculateFileSha256(Path filePath) throws IOException {
        return calculateFileSha256(filePath.toFile());
    }

    /**
     * Calculates the SHA-256 hash of a file.
     *
     * @param filePath the string path to the file to hash
     * @return the SHA-256 hash as a hexadecimal string
     * @throws IOException if an I/O error occurs reading from the file
     */
    public static String calculateFileSha256(String filePath) throws IOException {
        return calculateFileSha256(new File(filePath));
    }
}
