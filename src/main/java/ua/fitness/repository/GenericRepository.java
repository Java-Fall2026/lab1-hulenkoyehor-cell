package ua.fitness.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);

    private final String repositoryName;
    private final IdentityExtractor<T> identityExtractor;
    private final Map<String, T> items = new LinkedHashMap<>();

    public GenericRepository(String repositoryName, IdentityExtractor<T> identityExtractor) {
        if (repositoryName == null || repositoryName.isBlank()) {
            throw new IllegalArgumentException("Repository name must not be blank");
        }
        this.repositoryName = repositoryName.trim();
        this.identityExtractor = Objects.requireNonNull(identityExtractor, "IdentityExtractor must not be null");
    }

    public String getRepositoryName() {
        return repositoryName;
    }

    public void add(T entity) {
        Objects.requireNonNull(entity, "Entity must not be null");
        String id = validateAndExtractId(entity);
        if (items.containsKey(id)) {
            String msg = "Entity in '" + repositoryName + "' with identity '" + id + "' already exists";
            log.error("Failed to add duplicate entity: {}", msg);
            throw new DuplicateIdentityException(msg);
        }
        items.put(id, entity);
        log.info("Added entity to '{}' with identity '{}'", repositoryName, id);
    }

    public boolean addIfAbsent(T entity) {
        Objects.requireNonNull(entity, "Entity must not be null");
        String id = validateAndExtractId(entity);
        if (items.containsKey(id)) {
            log.warn("Skipped duplicate entity in '{}' with identity '{}'", repositoryName, id);
            return false;
        }
        items.put(id, entity);
        log.info("Added entity to '{}' with identity '{}'", repositoryName, id);
        return true;
    }

    public Optional<T> findByIdentity(String id) {
        if (id == null || id.isBlank()) {
            log.warn("Search in '{}' called with blank identity", repositoryName);
            return Optional.empty();
        }
        T found = items.get(id);
        if (found != null) {
            log.info("Found entity in '{}' with identity '{}'", repositoryName, id);
            return Optional.of(found);
        } else {
            log.warn("Entity in '{}' with identity '{}' was not found", repositoryName, id);
            return Optional.empty();
        }
    }

    public boolean removeByIdentity(String id) {
        if (id == null || id.isBlank()) {
            log.warn("Remove in '{}' called with blank identity", repositoryName);
            return false;
        }
        T removed = items.remove(id);
        if (removed != null) {
            log.info("Removed entity from '{}' with identity '{}'", repositoryName, id);
            return true;
        } else {
            log.warn("Cannot remove: entity in '{}' with identity '{}' not found", repositoryName, id);
            return false;
        }
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public Stream<T> stream() {
        return items.values().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        Objects.requireNonNull(comparator, "Comparator must not be null");
        List<T> sorted = stream()
                .sorted(comparator)
                .toList();
        log.info("Sorted '{}' using custom comparator, returned {} items", repositoryName, sorted.size());
        return sorted;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Objects.requireNonNull(order, "SortOrder must not be null");
        Comparator<String> keyComparator = (order == SortOrder.ASC)
                ? Comparator.naturalOrder()
                : Comparator.reverseOrder();

        List<T> sorted = items.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(keyComparator))
                .map(Map.Entry::getValue)
                .toList();

        log.info("Sorted '{}' by identity in {} order, returned {} items", repositoryName, order, sorted.size());
        return sorted;
    }

    public int size() {
        return items.size();
    }

    private String validateAndExtractId(T entity) {
        String id = identityExtractor.extractIdentity(entity);
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Extracted identity must not be null or blank");
        }
        return id;
    }
}
