package ua;

import ua.fitness.io.MemberLoader;
import ua.fitness.model.LockerRecord;
import ua.fitness.model.Member;
import ua.fitness.model.MembershipPass;
import ua.fitness.model.Trainer;
import ua.fitness.repository.DuplicateIdentityException;
import ua.fitness.repository.GenericRepository;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, StandardCharsets.UTF_8));

        System.out.println("=== 1. Три репозиторії різних типів (mutable класи та record) ===");
        GenericRepository<Member> memberRepo =
                new GenericRepository<>(Member.class, Member::getTaxId);

        GenericRepository<Trainer> trainerRepo =
                new GenericRepository<>(Trainer.class, Trainer::getTrainerId);

        GenericRepository<MembershipPass> passRepo =
                new GenericRepository<>(MembershipPass.class, MembershipPass::getPassCode);

        GenericRepository<LockerRecord> lockerRepo =
                new GenericRepository<>(LockerRecord.class, LockerRecord::lockerNumber);

        Member sampleMember = new Member("1234567890", "Єгор Гуленкой", LocalDate.of(2000, 5, 15));
        Trainer trainer = new Trainer("TR-01", "Олександр Власенко", "yoga");
        MembershipPass pass = MembershipPass.of(
                "PASS-100", sampleMember, "premium",
                LocalDate.now().minusDays(5), LocalDate.now().plusDays(25), 1500.0
        );
        LockerRecord locker = new LockerRecord("L-12", "Чоловіча роздягальня");

        trainerRepo.add(trainer);
        passRepo.add(pass);
        lockerRepo.add(locker);

        System.out.println("Пошук існуючого тренера (TR-01): " + trainerRepo.findByIdentity("TR-01"));
        System.out.println("Пошук відсутнього тренера (TR-99): " + trainerRepo.findByIdentity("TR-99"));
        System.out.println("Пошук шафки (record L-12): " + lockerRepo.findByIdentity("L-12"));

        System.out.println("\n=== 2. Наповнення репозиторію клієнтів із CSV-файла ===");
        List<Member> loadedMembers = MemberLoader.loadMembers(Path.of("data/members.csv"));
        for (Member m : loadedMembers) {
            boolean added = memberRepo.addIfAbsent(m);
            if (!added) {
                System.out.println("Пропущено дублікат із CSV-файла: taxId=" + m.getTaxId());
            }
        }
        System.out.println("Усього унікальних клієнтів після імпорту CSV: " + memberRepo.size());

        System.out.println("\n=== 3. Порівняння add() та addIfAbsent() при дублікаті ===");
        memberRepo.addIfAbsent(sampleMember);
        Member duplicateMember = new Member("1234567890", "Дублікат Клієнта", LocalDate.of(1998, 3, 10));

        boolean addedResult = memberRepo.addIfAbsent(duplicateMember);
        System.out.println("addIfAbsent повернув: " + addedResult + " (розмір репозиторію: " + memberRepo.size() + ")");

        try {
            memberRepo.add(duplicateMember);
        } catch (DuplicateIdentityException e) {
            System.out.println("add() кинув виключення: " + e.getMessage());
        }

        System.out.println("\n=== 4. Видалення наявного та відсутнього елемента ===");
        System.out.println("Видалення наявного (1234567890): " + memberRepo.removeByIdentity("1234567890"));
        System.out.println("Видалення відсутнього (0000000000): " + memberRepo.removeByIdentity("0000000000"));
        System.out.println("Поточний розмір memberRepo: " + memberRepo.size());
    }
}