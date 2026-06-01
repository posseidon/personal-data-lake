package com.personaldatalake.domain.utility;

import org.apache.commons.codec.digest.DigestUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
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

    /**
     * Extracts the file extension from a filename.
     *
     * @param fileName the name of the file
     * @return the extension (without dot) or empty string if none
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }

    // ========== Path Validation Methods ==========

    /**
     * Result of a path validation operation.
     * Provides both boolean outcome and optional error message.
     */
    public static class PathValidationResult {
        private final boolean valid;
        private final String errorMessage;

        private PathValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }

        public static PathValidationResult success() {
            return new PathValidationResult(true, null);
        }

        public static PathValidationResult failure(String errorMessage) {
            return new PathValidationResult(false, errorMessage);
        }

        public boolean isValid() {
            return valid;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        /**
         * Throws IllegalArgumentException if validation failed.
         *
         * @throws IllegalArgumentException if validation failed
         */
        public void orElseThrow() {
            if (!valid) {
                throw new IllegalArgumentException(errorMessage);
            }
        }

        /**
         * Returns error message if validation failed, null otherwise.
         * Useful for MCP tools that return error strings.
         *
         * @return error message or null
         */
        public String orNull() {
            return valid ? null : errorMessage;
        }
    }

    // ========== Low-Level Boolean Validation Methods ==========

    /**
     * Checks if a path exists.
     *
     * @param path the path to check
     * @return true if the path exists, false otherwise
     */
    public static boolean exists(Path path) {
        return path != null && Files.exists(path);
    }

    /**
     * Checks if a path is a directory.
     * Does not check if the path exists first.
     *
     * @param path the path to check
     * @return true if the path is a directory, false otherwise
     */
    public static boolean isDirectory(Path path) {
        return path != null && Files.isDirectory(path);
    }

    /**
     * Checks if a path is readable.
     *
     * @param path the path to check
     * @return true if the path is readable, false otherwise
     */
    public static boolean isReadable(Path path) {
        return path != null && Files.isReadable(path);
    }

    /**
     * Checks if a path is absolute.
     *
     * @param path the path to check
     * @return true if the path is absolute, false otherwise
     */
    public static boolean isAbsolute(Path path) {
        return path != null && path.isAbsolute();
    }

    /**
     * Checks if a path is a regular file.
     *
     * @param path the path to check
     * @return true if the path is a regular file, false otherwise
     */
    public static boolean isRegularFile(Path path) {
        return path != null && Files.isRegularFile(path);
    }

    // ========== Composite Validation Methods (Path Parameter) ==========

    /**
     * Validates that a path exists and is a directory.
     *
     * @param path the path to validate
     * @return validation result with details
     */
    public static PathValidationResult validateDirectory(Path path) {
        if (path == null) {
            return PathValidationResult.failure("Path cannot be null");
        }
        if (!Files.exists(path)) {
            return PathValidationResult.failure("Path does not exist: " + path);
        }
        if (!Files.isDirectory(path)) {
            return PathValidationResult.failure("Path is not a directory: " + path);
        }
        return PathValidationResult.success();
    }

    /**
     * Validates that a path is absolute, exists, and is a directory.
     * This matches the validation pattern used in FileHandler.
     *
     * @param path the path to validate
     * @return validation result with details
     */
    public static PathValidationResult validateAbsoluteDirectory(Path path) {
        if (path == null) {
            return PathValidationResult.failure("Path cannot be null");
        }
        if (!path.isAbsolute()) {
            return PathValidationResult.failure("File path must be absolute: " + path);
        }
        if (!Files.exists(path)) {
            return PathValidationResult.failure("File does not exist: " + path);
        }
        if (!Files.isDirectory(path)) {
            return PathValidationResult.failure("Path is not a directory: " + path);
        }
        return PathValidationResult.success();
    }

    /**
     * Validates that a path exists and is readable.
     * Common pattern for MCP tools.
     *
     * @param path the path to validate
     * @return validation result with details
     */
    public static PathValidationResult validateReadablePath(Path path) {
        if (path == null) {
            return PathValidationResult.failure("Path cannot be null");
        }
        if (!Files.exists(path)) {
            return PathValidationResult.failure("File does not exist: " + path);
        }
        if (!Files.isReadable(path)) {
            return PathValidationResult.failure("Cannot read file: " + path);
        }
        return PathValidationResult.success();
    }

    /**
     * Validates that a path exists and is a readable file (not directory).
     *
     * @param path the path to validate
     * @return validation result with details
     */
    public static PathValidationResult validateReadableFile(Path path) {
        if (path == null) {
            return PathValidationResult.failure("Path cannot be null");
        }
        if (!Files.exists(path)) {
            return PathValidationResult.failure("File does not exist: " + path);
        }
        if (!Files.isReadable(path)) {
            return PathValidationResult.failure("Cannot read file: " + path);
        }
        if (!Files.isRegularFile(path)) {
            return PathValidationResult.failure("Path is not a regular file: " + path);
        }
        return PathValidationResult.success();
    }

    /**
     * Validates that a file's size is within the specified range.
     *
     * @param path         the path to the file
     * @param minSizeBytes minimum size in bytes (null for no minimum)
     * @param maxSizeBytes maximum size in bytes (null for no maximum)
     * @return validation result with details
     */
    public static PathValidationResult validateFileSize(Path path, Long minSizeBytes, Long maxSizeBytes) {
        if (path == null) {
            return PathValidationResult.failure("Path cannot be null");
        }

        try {
            long size = Files.size(path);

            if (minSizeBytes != null && size < minSizeBytes) {
                return PathValidationResult.failure(
                        String.format("File size %d bytes is below minimum %d bytes: %s",
                                size, minSizeBytes, path));
            }

            if (maxSizeBytes != null && size > maxSizeBytes) {
                return PathValidationResult.failure(
                        String.format("File size %d bytes exceeds maximum %d bytes: %s",
                                size, maxSizeBytes, path));
            }

            return PathValidationResult.success();
        } catch (IOException e) {
            return PathValidationResult.failure("Could not determine file size: " + e.getMessage());
        }
    }

    // ========== String Overload Methods ==========

    /**
     * String overload for validateDirectory.
     *
     * @param pathString the path string to validate
     * @return validation result with details
     */
    public static PathValidationResult validateDirectory(String pathString) {
        if (pathString == null || pathString.isEmpty()) {
            return PathValidationResult.failure("Path string cannot be null or empty");
        }
        return validateDirectory(Path.of(pathString));
    }

    /**
     * String overload for validateAbsoluteDirectory.
     *
     * @param pathString the path string to validate
     * @return validation result with details
     */
    public static PathValidationResult validateAbsoluteDirectory(String pathString) {
        if (pathString == null || pathString.isEmpty()) {
            return PathValidationResult.failure("Path string cannot be null or empty");
        }
        return validateAbsoluteDirectory(Path.of(pathString));
    }

    /**
     * String overload for validateReadablePath.
     *
     * @param pathString the path string to validate
     * @return validation result with details
     */
    public static PathValidationResult validateReadablePath(String pathString) {
        if (pathString == null || pathString.isEmpty()) {
            return PathValidationResult.failure("Path string cannot be null or empty");
        }
        return validateReadablePath(Path.of(pathString));
    }

    /**
     * String overload for validateReadableFile.
     *
     * @param pathString the path string to validate
     * @return validation result with details
     */
    public static PathValidationResult validateReadableFile(String pathString) {
        if (pathString == null || pathString.isEmpty()) {
            return PathValidationResult.failure("Path string cannot be null or empty");
        }
        return validateReadableFile(Path.of(pathString));
    }
}
