package ua.fitness.repository;

/**
 * Thrown when an attempt is made to add an entity whose identity already exists in the repository.
 */
public class DuplicateIdentityException extends IllegalStateException {

    public DuplicateIdentityException(String typeName, String identity) {
        super("Entity of type '" + typeName + "' with identity '" + identity + "' already exists.");
    }
}