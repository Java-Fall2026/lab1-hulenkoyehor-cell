package ua.fitness.loader;

import java.nio.file.Path;
import java.util.List;

/**
 * Summary of loading a single data file into a repository.
 *
 * @param file     source file path
 * @param read     total records read from file
 * @param added    valid unique records added to repository
 * @param rejected list of rejected records or file-level errors
 */
public record LoadResult(Path file, int read, int added, List<RejectedRecord> rejected) {
    public LoadResult {
        rejected = rejected != null ? List.copyOf(rejected) : List.of();
    }

    public int rejectedCount() {
        return rejected.size();
    }
}