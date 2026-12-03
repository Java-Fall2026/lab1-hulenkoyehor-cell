package ua.fitness.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.fitness.model.Member;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class MemberRepository extends GenericRepository<Member> {
    private static final Logger log = LoggerFactory.getLogger(MemberRepository.class);

    public MemberRepository() {
        super("members", Member::getTaxId);
    }

    public List<Member> findAllSortedByName() {
        log.info("Sorting '{}' by fullName ASC", getRepositoryName());
        return findAllSorted(Comparator.comparing(Member::getFullName));
    }

    public List<Member> findAllSortedByBirthDateAndName() {
        log.info("Sorting '{}' by birthDate (nullsLast) then fullName", getRepositoryName());
        Comparator<Member> comparator = Comparator
                .comparing(Member::getBirthDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Member::getFullName);
        return findAllSorted(comparator);
    }

    public List<Member> searchByNameContaining(String query) {
        if (query == null || query.isBlank()) {
            log.warn("Search by name in '{}' called with blank query", getRepositoryName());
            return List.of();
        }
        String lowerQuery = query.trim().toLowerCase();
        List<Member> result = stream()
                .filter(m -> m.getFullName().toLowerCase().contains(lowerQuery))
                .sorted()
                .toList();

        logSearchResult("name contains '" + query + "'", result.size());
        return result;
    }

    public List<Member> searchByBirthDateRange(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "Start date must not be null");
        Objects.requireNonNull(to, "End date must not be null");
        List<Member> result = stream()
                .filter(m -> !m.getBirthDate().isBefore(from) && !m.getBirthDate().isAfter(to))
                .sorted()
                .toList();

        logSearchResult("birthDate between " + from + " and " + to, result.size());
        return result;
    }

    public List<Member> searchByNameAndMaxBirthDate(String nameFragment, LocalDate maxBirthDate) {
        Objects.requireNonNull(nameFragment, "Name fragment must not be null");
        Objects.requireNonNull(maxBirthDate, "Max birth date must not be null");
        String lowerFragment = nameFragment.trim().toLowerCase();
        List<Member> result = stream()
                .filter(m -> m.getFullName().toLowerCase().contains(lowerFragment))
                .filter(m -> !m.getBirthDate().isAfter(maxBirthDate))
                .sorted()
                .toList();

        logSearchResult("name contains '" + nameFragment + "' AND birthDate <= " + maxBirthDate, result.size());
        return result;
    }

    public Optional<Member> findFirstByExactName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            log.warn("Search for exact name in '{}' called with blank value", getRepositoryName());
            return Optional.empty();
        }
        Optional<Member> found = stream()
                .filter(m -> m.getFullName().equalsIgnoreCase(fullName.trim()))
                .findFirst();

        if (found.isPresent()) {
            log.info("Found single member in '{}' with exact name '{}'", getRepositoryName(), fullName);
        } else {
            log.warn("No member found in '{}' with exact name '{}'", getRepositoryName(), fullName);
        }
        return found;
    }

    public Map<Integer, List<Member>> groupByBirthYear() {
        Map<Integer, List<Member>> grouped = stream()
                .collect(Collectors.groupingBy(m -> m.getBirthDate().getYear()));
        log.info("Grouped '{}' by birth year into {} groups", getRepositoryName(), grouped.size());
        return grouped;
    }

    private void logSearchResult(String criteria, int count) {
        if (count == 0) {
            log.warn("Search in '{}' by [{}] returned 0 results", getRepositoryName(), criteria);
        } else {
            log.info("Search in '{}' by [{}] found {} items", getRepositoryName(), criteria, count);
        }
    }
}
