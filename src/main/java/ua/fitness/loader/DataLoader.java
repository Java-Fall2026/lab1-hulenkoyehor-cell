package ua.fitness.loader;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.fitness.repository.GenericRepository;
import ua.fitness.storage.FileStorage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Loads entities from a file using {@link FileStorage}, validates them with Jakarta Validation,
 * filters out invalid records and duplicates, and populates the target {@link GenericRepository}.
 */
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);
    private final Validator validator;

    public DataLoader() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public DataLoader(Validator validator) {
        this.validator = Objects.requireNonNull(validator, "Validator must not be null");
    }

    /**
     * Reads, validates, and loads entities from a file into the given repository.
     * File read errors, validation errors, and identity duplicates do not abort loading;
     * they are recorded in {@link LoadResult}.
     *
     * @param file       path to the JSON or YAML data file
     * @param storage    storage instance for the entity type
     * @param repository target repository
     * @param <T>        entity type
     * @return loading summary containing counts and rejected entries
     */
    public <T> LoadResult load(Path file, FileStorage<T> storage, GenericRepository<T> repository) {
        Objects.requireNonNull(file, "File path must not be null");
        Objects.requireNonNull(storage, "FileStorage must not be null");
        Objects.requireNonNull(repository, "Repository must not be null");

        List<RejectedRecord> rejected = new ArrayList<>();
        List<T> items;

        try {
            items = storage.load(file);
        } catch (Exception e) {
            String reason = "Failed to read file '" + file + "': " + e.getMessage();
            log.error("File loading failed for {}: {}", file, e.getMessage());
            rejected.add(new RejectedRecord(0, "file", reason));
            log.info("File summary [{}]: read=0, added=0, rejected={}", file, rejected.size());
            return new LoadResult(file, 0, 0, rejected);
        }

        int readCount = items.size();
        int addedCount = 0;

        for (int i = 0; i < items.size(); i++) {
            int recordNumber = i + 1;
            T item = items.get(i);

            if (item == null) {
                RejectedRecord nullRejection = new RejectedRecord(recordNumber, "record", "Запис є порожнім (null)");
                rejected.add(nullRejection);
                log.warn("Rejected record #{} in {}: {}", recordNumber, file, nullRejection.message());
                continue;
            }

            Set<ConstraintViolation<T>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                List<ConstraintViolation<T>> sortedViolations = violations.stream()
                        .sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
                        .toList();

                for (ConstraintViolation<T> violation : sortedViolations) {
                    String path = violation.getPropertyPath().toString();
                    String fieldName = path.isEmpty() ? "object" : path;
                    RejectedRecord rejection = new RejectedRecord(recordNumber, fieldName, violation.getMessage());
                    rejected.add(rejection);
                    log.warn("Rejected record #{} in {} [{}]: {}", recordNumber, file, fieldName, violation.getMessage());
                }
                continue;
            }

            try {
                repository.add(item);
                addedCount++;
            } catch (RuntimeException e) {
                RejectedRecord dupRejection = new RejectedRecord(recordNumber, "identity", "Дублікат ідентичності запису: " + e.getMessage());
                rejected.add(dupRejection);
                log.warn("Rejected record #{} in {}: duplicate identity ({})", recordNumber, file, e.getMessage());
            }
        }

        log.info("File summary [{}]: read={}, added={}, rejected={}", file, readCount, addedCount, rejected.size());
        return new LoadResult(file, readCount, addedCount, rejected);
    }
}