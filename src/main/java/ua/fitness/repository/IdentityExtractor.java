package ua.fitness.repository;

/**
 * Functional interface for extracting a unique string identifier from an entity.
 *
 * @param <T> the type of the entity
 */
@FunctionalInterface
public interface IdentityExtractor<T> {
    String identityOf(T item);
}