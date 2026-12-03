package ua.fitness.repository;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String extractIdentity(T entity);
}
