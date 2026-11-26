package ua;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.fitness.model.Member;
import ua.fitness.model.MembershipPass;
import ua.fitness.repository.MemberRepository;
import ua.fitness.repository.MembershipPassRepository;
import ua.fitness.repository.SortOrder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));

        System.out.println("=== 1. Наповнення доменних репозиторіїв ===");
        MemberRepository memberRepo = new MemberRepository();
        MembershipPassRepository passRepo = new MembershipPassRepository();

        Member m1 = new Member("3334445556", "Олена Коваленко", LocalDate.of(1998, 3, 12));
        Member m2 = new Member("1112223334", "Єгор Гуленкой", LocalDate.of(2000, 5, 15));
        Member m3 = new Member("2223334445", "Андрій Мельник", LocalDate.of(1998, 11, 20));
        Member m4 = new Member("4445556667", "Ірина Бондаренко", LocalDate.of(1992, 7, 4));

        memberRepo.add(m1);
        memberRepo.add(m2);
        memberRepo.add(m3);
        memberRepo.add(m4);

        LocalDate today = LocalDate.now();
        MembershipPass p1 = MembershipPass.of("PASS-300", m1, "premium", today.minusDays(10), today.plusDays(20), 1500.50);
        MembershipPass p2 = MembershipPass.of("PASS-100", m2, "standard", today.minusDays(5), today.plusDays(25), 800.00);
        MembershipPass p3 = MembershipPass.of("PASS-200", m3, "premium", today.minusDays(2), today.plusDays(28), 1500.75);
        MembershipPass p4 = MembershipPass.of("PASS-400", m4, "vip", today.minusDays(40), today.minusDays(5), 2500.00);

        passRepo.add(p1);
        passRepo.add(p2);
        passRepo.add(p3);
        passRepo.add(p4);

        System.out.println("\n=== 2. Природний порядок та доменне сортування ===");
        List<Member> naturalMembers = new ArrayList<>(memberRepo.findAll());
        Collections.sort(naturalMembers);
        naturalMembers.forEach(m -> System.out.println("  " + m.getTaxId() + " -> " + m.getFullName()));

        memberRepo.findAllSortedByBirthDateAndName()
                .forEach(m -> System.out.println("  " + m.getBirthDate() + " -> " + m.getFullName()));

        passRepo.findAllSortedByTypeAndPriceDesc()
                .forEach(p -> System.out.println("  " + p.getType() + " | " + p.getPrice() + " грн | " + p.getPassCode()));

        System.out.println("\n=== 3. Сортування за ключем ідентичності (ASC та DESC) ===");
        System.out.println("ASC: " + passRepo.findAllSortedByIdentity(SortOrder.ASC).stream().map(MembershipPass::getPassCode).toList());
        System.out.println("DESC: " + passRepo.findAllSortedByIdentity(SortOrder.DESC).stream().map(MembershipPass::getPassCode).toList());

        System.out.println("\n=== 4. TreeSet із компаратором за типом абонемента ===");
        Set<MembershipPass> passesByType = new TreeSet<>(Comparator.comparing(MembershipPass::getType));
        passesByType.add(p1);
        passesByType.add(p3);
        System.out.println("p1.equals(p3): " + p1.equals(p3) + ", розмір TreeSet: " + passesByType.size());

        System.out.println("\n=== 5. Пошук через Stream API ===");
        System.out.println("За іменем 'енко': " + memberRepo.searchByNameContaining("енко").size());
        System.out.println("За ціною 800..1501: " + passRepo.searchByPriceRange(800.0, 1501.0).size());
        System.out.println("Активні > 1000 грн: " + passRepo.searchActivePassesAbovePrice(today, 1000.0).size());

        System.out.println("\n=== 6. Робота з Optional ===");
        memberRepo.findFirstByExactName("Олена Коваленко")
                .map(Member::getTaxId)
                .ifPresent(id -> System.out.println("Знайдено РНОКПП: " + id));

        Member guest = memberRepo.findFirstByExactName("Невідомий")
                .orElseGet(() -> new Member("9999999999", "Гість", LocalDate.of(2000, 1, 1)));
        System.out.println("orElseGet: " + guest.getFullName());

        System.out.println("orElse: " + passRepo.findFirstPassByMemberTaxId("0000000000").map(MembershipPass::getPassCode).orElse("Не знайдено"));

        System.out.println("\n=== 7. Групування та агрегація ===");
        System.out.println("За роком народження: " + memberRepo.groupByBirthYear().keySet());
        System.out.println("За типом плану: " + passRepo.countByPlanType());
        System.out.println("Загальна виручка: " + passRepo.calculateTotalRevenue());

        System.out.println("\n=== 8. Одноразовість Stream ===");
        Stream<Member> s = memberRepo.stream();
        System.out.println("Перший виклик count(): " + s.count());
        try {
            s.count();
        } catch (IllegalStateException e) {
            log.error("Stream already consumed: {}", e.getMessage());
            System.out.println("Перехоплено виключення: " + e.getMessage());
        }
    }
}