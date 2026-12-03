package ua.fitness.loader;

/**
 * Represents a rejected record or file-level failure encountered during data loading.
 *
 * @param recordIndex 1-based record index in the file (0 if file-level failure)
 * @param field       violated field name, "identity" for duplicates, or "file" for file errors
 * @param message     explanation of why the record or file was rejected
 */
public record RejectedRecord(int recordIndex, String field, String message) {
    @Override
    public String toString() {
        if (recordIndex <= 0) {
            return "[" + field + "] " + message;
        }
        return "Запис #" + recordIndex + " [" + field + "]: " + message;
    }
}