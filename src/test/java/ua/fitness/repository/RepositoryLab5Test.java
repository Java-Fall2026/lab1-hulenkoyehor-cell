package ua.fitness.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.fitness.model.Member;
import ua.fitness.model.MembershipPass;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryLab5Test {

    private MemberRepository memberRepo;
    private MembershipPassRepository passRepo;

    private Member m1;
    private Member m2;
    private Member m3;

    private MembershipPass p1;
    private MembershipPass p2;
    private MembershipPass p3;

    @BeforeEach
    void setUp() {
        memberRepo = new MemberRepository();
        passRepo = new MembershipPassRepository();

        m1 = new Member("3333333333", "Олена Коваленко", LocalDate.of(1998, 5, 10));
        m2 = new Member("1111111111", "Андрій Мельник", LocalDate.of(1998, 2, 15));
        m3 = new Member("2222222222", "Богдан Шевченко", LocalDate.of(2001, 9, 1));

        memberRepo.add(m1);
        memberRepo.add(m2);
        memberRepo.add(m3);

        LocalDate today = LocalDate.now();
        p1 = MembershipPass.of("PASS-30", m1, "premium", today.minusDays(5), today.plusDays(25), 1500.75);
        p2 = MembershipPass.of("PASS-10", m2, "premium", today.minusDays(5), today.plusDays(25), 1500.25);
        p3 = MembershipPass.of("PASS-20", m3, "standard", today.minusDays(20), today.minusDays(1), 850.00);

        passRepo.add(p1);
        passRepo.add(p2);
        passRepo.add(p3);
    }

    @Test
    @DisplayName("Natural order via Collections.sort orders members by taxId")
    void testNaturalOrderSorting() {
        List<Member> members = new ArrayList<>(memberRepo.findAll());
        Collections.sort(members);
        assertEquals(List.of(m2, m3, m1), members);
    }

    @Test
    @DisplayName("Multi-level comparator sorts by primary key then secondary key")
    void testMultiLevelComparator() {
        Member sameBirthDate = new Member("4444444444", "Аліна Коваленко", LocalDate.of(1998, 5, 10));
        memberRepo.add(sameBirthDate);

        List<Member> sorted = memberRepo.findAllSortedByBirthDateAndName();
        assertEquals(List.of(m2, sameBirthDate, m1, m3), sorted);
    }

    @Test
    @DisplayName("findAllSortedByIdentity returns mutually reversed lists for ASC and DESC")
    void testFindAllSortedByIdentityAscAndDesc() {
        List<MembershipPass> asc = passRepo.findAllSortedByIdentity(SortOrder.ASC);
        List<MembershipPass> desc = passRepo.findAllSortedByIdentity(SortOrder.DESC);

        assertEquals(List.of(p2, p3, p1), asc);
        assertEquals(asc.reversed(), desc);
    }

    @Test
    @DisplayName("Fractional prices differing by less than 1.0 are sorted accurately")
    void testFractionalPriceComparison() {
        List<MembershipPass> sortedByPrice = passRepo.findAllSortedByPrice();
        assertEquals(List.of(p3, p2, p1), sortedByPrice);
    }

    @Test
    @DisplayName("TreeSet with comparator inconsistent with equals treats equal-key objects as duplicates")
    void testTreeSetInconsistentWithEquals() {
        Set<MembershipPass> byTypeSet = new TreeSet<>(Comparator.comparing(MembershipPass::getType));
        byTypeSet.add(p1);
        byTypeSet.add(p2);

        assertNotEquals(p1, p2);
        assertEquals(1, byTypeSet.size());
    }

    @Test
    @DisplayName("Search by numeric range excludes boundary-exceeding items")
    void testSearchByPriceRange() {
        List<MembershipPass> found = passRepo.searchByPriceRange(1500.00, 1500.50);
        assertEquals(List.of(p2), found);
    }

    @Test
    @DisplayName("Search by two criteria returns only items matching both conditions")
    void testSearchByTwoCriteria() {
        LocalDate today = LocalDate.now();
        List<MembershipPass> found = passRepo.searchActivePassesAbovePrice(today, 1500.50);
        assertEquals(List.of(p1), found);
    }

    @Test
    @DisplayName("Search for single object returns Optional.empty when no match exists")
    void testFindSingleObjectReturnsEmptyOptional() {
        Optional<Member> missing = memberRepo.findFirstByExactName("Неіснуючий Користувач");
        assertTrue(missing.isEmpty());
    }

    @Test
    @DisplayName("groupingBy produces expected group count and group sizes")
    void testGroupingByBirthYear() {
        Map<Integer, List<Member>> byYear = memberRepo.groupByBirthYear();
        assertEquals(2, byYear.size());
        assertEquals(2, byYear.get(1998).size());
        assertEquals(1, byYear.get(2001).size());
    }

    @Test
    @DisplayName("Aggregation on empty repository does not throw and returns zero")
    void testAggregationOnEmptyRepository() {
        MembershipPassRepository emptyRepo = new MembershipPassRepository();
        assertEquals(0.0, emptyRepo.calculateTotalRevenue(), 0.0001);
        assertTrue(emptyRepo.countByPlanType().isEmpty());
    }

    @Test
    @DisplayName("Reusing an already consumed stream throws IllegalStateException")
    void testStreamCannotBeReused() {
        Stream<Member> stream = memberRepo.stream();
        assertEquals(3, stream.count());
        assertThrows(IllegalStateException.class, stream::count);
    }

    @Test
    @DisplayName("Distinct plan types extraction maps, deduplicates, and sorts plan names")
    void testDistinctPlanTypes() {
        List<String> types = passRepo.getDistinctPlanTypes();
        assertEquals(List.of("PREMIUM", "STANDARD"), types);
    }
}