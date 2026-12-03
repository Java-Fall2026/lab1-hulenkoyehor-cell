package ua.fitness.storage;

import java.nio.file.Path;

/**
 * Supported serialization file formats determined by file extension.
 */
public enum DataFormat {
    JSON,
    YAML;

    /**
     * Resolves {@link DataFormat} from the given file path extension.
     *
     * @param file path to the data file
     * @return resolved data format
     * @throws IllegalArgumentException if extension is missing or unsupported
     */
    public static DataFormat fromPath(Path file) {
        if (file == null || file.getFileName() == null) {
            throw new IllegalArgumentException("File path must not be null");
        }
        String fileName = file.getFileName().toString().toLowerCase();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("File has no extension: " + file);
        }
        String ext = fileName.substring(dotIndex + 1);
        return switch (ext) {
            case "json" -> JSON;
            case "yaml", "yml" -> YAML;
            default -> throw new IllegalArgumentException("Unsupported file format extension: ." + ext);
        };
    }
}