package ua;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.fitness.loader.DataLoader;
import ua.fitness.loader.LoadResult;
import ua.fitness.loader.RejectedRecord;
import ua.fitness.model.Member;
import ua.fitness.model.MembershipPass;
import ua.fitness.repository.MemberRepository;
import ua.fitness.repository.MembershipPassRepository;
import ua.fitness.storage.AppConfig;
import ua.fitness.storage.FileStorage;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Entry point demonstrating configuration loading, file serialization/deserialization (JSON & YAML),
 * Jakarta Bean Validation with custom cross-field constraints, and fault-tolerant data loading.
 */
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        log.info("Starting Lab 6 application");

        // 1. Reading configuration from app.properties
        AppConfig config = new AppConfig("app.properties");
        Path membersPath = config.getRequiredPath("data.members.file");
        Path passesPath = config.getRequiredPath("data.passes.file");
        Path brokenPath = config.getRequiredPath("data.broken.file");
        Path exportedMembersPath = config.getRequiredPath("data.export.members.file");
        Path exportedPassesPath = config.getRequiredPath("data.export.passes.file");

        System.out.println("=== 1. Конфігурація успішно прочитана з app.properties ===");
        System.out.println("Файл клієнтів:   " + membersPath);
        System.out.println("Файл абонементів: " + passesPath);
        System.out.println("Битий файл:       " + brokenPath);
        System.out.println();

        FileStorage<Member> memberStorage = new FileStorage<>(Member.class);
        FileStorage<MembershipPass> passStorage = new FileStorage<>(MembershipPass.class);
        DataLoader dataLoader = new DataLoader();

        MemberRepository memberRepo = new MemberRepository();
        MembershipPassRepository passRepo = new MembershipPassRepository();

        // 2 & 3. Loading both valid files with summaries and line-by-line rejected records
        System.out.println("=== 2. Завантаження файлу клієнтів (JSON) ===");
        LoadResult membersResult = dataLoader.load(membersPath, memberStorage, memberRepo);
        printLoadSummary(membersResult);

        System.out.println("=== 3. Завантаження файлу абонементів (YAML) ===");
        LoadResult passesResult = dataLoader.load(passesPath, passStorage, passRepo);
        printLoadSummary(passesResult);

        // 4. Attempting to load broken.json without crashing
        System.out.println("=== 4. Спроба завантаження синтаксично битого файлу ===");
        MemberRepository brokenRepo = new MemberRepository();
        LoadResult brokenResult = dataLoader.load(brokenPath, memberStorage, brokenRepo);
        printLoadSummary(brokenResult);

        // 5. Modifying repositories and saving to new files (cross-format: JSON -> YAML, YAML -> JSON)
        System.out.println("=== 5. Зміна репозиторіїв та збереження у нові файли ===");
        Member newMember = new Member("9999999999", "Тарас Ковальчук", LocalDate.of(1998, 5, 20));
        memberRepo.add(newMember);

        MembershipPass newPass = MembershipPass.of(
                "PASS-999",
                newMember,
                "VIP",
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2027, 5, 1),
                5200.0
        );
        passRepo.add(newPass);

        List<Member> membersToSave = memberRepo.findAll();
        List<MembershipPass> passesToSave = passRepo.findAll();

        memberStorage.save(exportedMembersPath, membersToSave);
        passStorage.save(exportedPassesPath, passesToSave);
        System.out.println("Збережено клієнтів (" + membersToSave.size() + ") у " + exportedMembersPath);
        System.out.println("Збережено абонементів (" + passesToSave.size() + ") у " + exportedPassesPath);
        System.out.println();

        // 6. Reloading saved files and verifying content matches
        System.out.println("=== 6. Повторне завантаження збережених файлів ===");
        List<Member> reloadedMembers = memberStorage.load(exportedMembersPath);
        List<MembershipPass> reloadedPasses = passStorage.load(exportedPassesPath);

        System.out.println("Збіг списку клієнтів:   " + membersToSave.equals(reloadedMembers)
                + " (записів: " + reloadedMembers.size() + ")");
        System.out.println("Збіг списку абонементів: " + passesToSave.equals(reloadedPasses)
                + " (записів: " + reloadedPasses.size() + ")");

        log.info("Lab 6 execution completed successfully");
    }

    private static void printLoadSummary(LoadResult result) {
        System.out.printf("Файл: %s | Прочитано: %d | Додано: %d | Відкинуто: %d%n",
                result.file(), result.read(), result.added(), result.rejectedCount());
        for (RejectedRecord rejection : result.rejected()) {
            System.out.println("  - " + rejection);
        }
        System.out.println();
    }
}