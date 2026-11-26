package ua.fitness.repository;

import ua.fitness.model.Member;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Compares O(1) Map lookup in GenericRepository against O(n) linear search in List.
 */
public class SearchBenchmark {

    private static final int DATASET_SIZE = 100_000;
    private static final int WARMUP_ITERATIONS = 5_000;
    private static final int MEASURE_ITERATIONS = 21;

    public static void main(String[] args) {
        IdentityExtractor<Member> extractor = Member::getTaxId;
        GenericRepository<Member> repository = new GenericRepository<>(Member.class, extractor);

        LocalDate defaultBirthDate = LocalDate.of(1995, 1, 1);
        for (int i = 0; i < DATASET_SIZE; i++) {
            String taxId = String.format("TAX-%06d", i);
            repository.addIfAbsent(new Member(taxId, "Member " + i, defaultBirthDate));
        }

        // Extract list once before measurements so list copying is not measured
        List<Member> listSnapshot = repository.findAll();

        String firstId = "TAX-000000";
        String lastId = String.format("TAX-%06d", DATASET_SIZE - 1);
        String missingId = "TAX-999999";

        // Warmup JVM JIT
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            repository.findByIdentity(lastId);
            linearSearch(listSnapshot, lastId, extractor);
        }

        System.out.println("=== Benchmark Results (100,000 Member items, median of " + MEASURE_ITERATIONS + " runs, ns) ===");
        runScenario("First element (" + firstId + ")", repository, listSnapshot, firstId, extractor);
        runScenario("Last element (" + lastId + ")", repository, listSnapshot, lastId, extractor);
        runScenario("Missing element (" + missingId + ")", repository, listSnapshot, missingId, extractor);
    }

    private static void runScenario(
            String label,
            GenericRepository<Member> repo,
            List<Member> list,
            String targetId,
            IdentityExtractor<Member> extractor) {

        List<Long> mapTimes = new ArrayList<>(MEASURE_ITERATIONS);
        List<Long> listTimes = new ArrayList<>(MEASURE_ITERATIONS);

        for (int i = 0; i < MEASURE_ITERATIONS; i++) {
            long startMap = System.nanoTime();
            repo.findByIdentity(targetId);
            mapTimes.add(System.nanoTime() - startMap);

            long startList = System.nanoTime();
            linearSearch(list, targetId, extractor);
            listTimes.add(System.nanoTime() - startList);
        }

        System.out.printf("%-34s | Map: %8d ns | List: %10d ns%n",
                label, median(mapTimes), median(listTimes));
    }

    private static long median(List<Long> values) {
        Collections.sort(values);
        return values.get(values.size() / 2);
    }

    private static <E> Optional<E> linearSearch(
            List<E> items, String identity, IdentityExtractor<E> extractor) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}