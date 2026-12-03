package ua.fitness.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.fitness.model.MembershipPass;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class MembershipPassRepository extends GenericRepository<MembershipPass> {
    private static final Logger log = LoggerFactory.getLogger(MembershipPassRepository.class);

    public MembershipPassRepository() {
        super("membership_passes", MembershipPass::getPassCode);
    }

    public List<MembershipPass> findAllSortedByPrice() {
        log.info("Sorting '{}' by price ASC", getRepositoryName());
        return findAllSorted((p1, p2) -> Double.compare(p1.getPrice(), p2.getPrice()));
    }

    public List<MembershipPass> findAllSortedByTypeAndPriceDesc() {
        log.info("Sorting '{}' by type ASC, then price DESC", getRepositoryName());
        Comparator<MembershipPass> comparator = Comparator
                .comparing(MembershipPass::getType, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Comparator.comparingDouble(MembershipPass::getPrice).reversed())
                .thenComparing(MembershipPass::getPassCode);
        return findAllSorted(comparator);
    }

    public List<MembershipPass> searchByType(String type) {
        if (type == null || type.isBlank()) {
            log.warn("Search by type in '{}' called with blank value", getRepositoryName());
            return List.of();
        }
        String normalized = type.trim().toUpperCase();
        List<MembershipPass> result = stream()
                .filter(p -> p.getType().equalsIgnoreCase(normalized))
                .sorted()
                .toList();

        logSearchResult("type == '" + normalized + "'", result.size());
        return result;
    }

    public List<MembershipPass> searchByPriceRange(double minPrice, double maxPrice) {
        List<MembershipPass> result = stream()
                .filter(p -> Double.compare(p.getPrice(), minPrice) >= 0
                          && Double.compare(p.getPrice(), maxPrice) <= 0)
                .sorted(Comparator.comparingDouble(MembershipPass::getPrice))
                .toList();

        logSearchResult("price between " + minPrice + " and " + maxPrice, result.size());
        return result;
    }

    public List<MembershipPass> searchActivePassesAbovePrice(LocalDate date, double minPrice) {
        Objects.requireNonNull(date, "Date must not be null");
        List<MembershipPass> result = stream()
                .filter(p -> !date.isBefore(p.getStartDate()) && !date.isAfter(p.getEndDate()))
                .filter(p -> Double.compare(p.getPrice(), minPrice) >= 0)
                .sorted()
                .toList();

        logSearchResult("active on " + date + " AND price >= " + minPrice, result.size());
        return result;
    }

    public Optional<MembershipPass> findFirstPassByMemberTaxId(String taxId) {
        if (taxId == null || taxId.isBlank()) {
            log.warn("Search pass by member taxId in '{}' called with blank value", getRepositoryName());
            return Optional.empty();
        }
        Optional<MembershipPass> found = stream()
                .filter(p -> p.getMember().getTaxId().equals(taxId.trim()))
                .findFirst();

        if (found.isPresent()) {
            log.info("Found pass in '{}' for member taxId '{}'", getRepositoryName(), taxId);
        } else {
            log.warn("No pass found in '{}' for member taxId '{}'", getRepositoryName(), taxId);
        }
        return found;
    }

    public List<String> getDistinctPlanTypes() {
        List<String> types = stream()
                .map(MembershipPass::getType)
                .distinct()
                .sorted()
                .toList();
        log.info("Extracted {} distinct plan types from '{}'", types.size(), getRepositoryName());
        return types;
    }

    public Map<String, Long> countByPlanType() {
        Map<String, Long> counts = stream()
                .collect(Collectors.groupingBy(MembershipPass::getType, Collectors.counting()));
        log.info("Counted passes by plan type in '{}': {}", getRepositoryName(), counts);
        return counts;
    }

    public double calculateTotalRevenue() {
        double total = stream()
                .map(MembershipPass::getPrice)
                .reduce(0.0, Double::sum);
        log.info("Calculated total revenue in '{}': {}", getRepositoryName(), total);
        return total;
    }

    private void logSearchResult(String criteria, int count) {
        if (count == 0) {
            log.warn("Search in '{}' by [{}] returned 0 results", getRepositoryName(), criteria);
        } else {
            log.info("Search in '{}' by [{}] found {} items", getRepositoryName(), criteria, count);
        }
    }
}
