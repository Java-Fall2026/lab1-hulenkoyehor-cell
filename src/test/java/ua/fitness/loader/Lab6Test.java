package ua.fitness.loader;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ua.fitness.model.Member;
import ua.fitness.model.MembershipPass;
import ua.fitness.repository.MemberRepository;
import ua.fitness.storage.AppConfig;
import ua.fitness.storage.FileStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lab 6: FileStorage, Bean Validation, Custom Constraint, and Fault-Tolerant DataLoader")
class Lab6Test {

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    @DisplayName("JSON: saving and loading returns an equal list of entities")
    void jsonSaveAndLoadReturnsEqualList(@TempDir Path tempDir) throws IOException {
        FileStorage<Member> storage = new FileStorage<>(Member.class);
        Path file = tempDir.resolve("members.json");

        List<Member> original = List.of(
                new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12)),
                new Member("1000000002", "Yehor Hulenkoi", LocalDate.of(2001, 7, 19))
        );

        storage.save(file, original);
        List<Member> loaded = storage.load(file);

        assertEquals(original, loaded);
        assertEquals(original.get(0).getFullName(), loaded.get(0).getFullName());
        assertEquals(original.get(0).getBirthDate(), loaded.get(0).getBirthDate());
    }

    @Test
    @DisplayName("YAML: saving and loading returns an equal list of entities")
    void yamlSaveAndLoadReturnsEqualList(@TempDir Path tempDir) throws IOException {
        FileStorage<MembershipPass> storage = new FileStorage<>(MembershipPass.class);
        Path file = tempDir.resolve("passes.yaml");

        Member member = new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12));
        List<MembershipPass> original = List.of(
                MembershipPass.of("PASS-101", member, "VIP", LocalDate.of(2026, 1, 10), LocalDate.of(2026, 7, 10), 4200.0)
        );

        storage.save(file, original);
        List<MembershipPass> loaded = storage.load(file);

        assertEquals(original, loaded);
        assertEquals(original.get(0).getStartDate(), loaded.get(0).getStartDate());
        assertEquals(original.get(0).getPrice(), loaded.get(0).getPrice());
    }

    @Test
    @DisplayName("Dates in saved JSON and YAML files are serialized as ISO-8601 strings")
    void datesAreSerializedAsIsoStrings(@TempDir Path tempDir) throws IOException {
        FileStorage<Member> storage = new FileStorage<>(Member.class);
        Path jsonFile = tempDir.resolve("dates.json");
        Path yamlFile = tempDir.resolve("dates.yaml");

        List<Member> members = List.of(
                new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12))
        );

        storage.save(jsonFile, members);
        storage.save(yamlFile, members);

        String jsonContent = Files.readString(jsonFile);
        String yamlContent = Files.readString(yamlFile);

        assertTrue(jsonContent.contains("\"1995-03-12\""), "JSON should contain ISO date string");
        assertFalse(jsonContent.contains("[ 1995, 3, 12 ]"), "JSON must not serialize dates as arrays");
        assertTrue(yamlContent.contains("1995-03-12"), "YAML should contain ISO date string");
    }

    @Test
    @DisplayName("Unsupported file extension throws IllegalArgumentException")
    void unsupportedFileExtensionThrowsException(@TempDir Path tempDir) {
        FileStorage<Member> storage = new FileStorage<>(Member.class);
        Path xmlFile = tempDir.resolve("members.xml");

        assertThrows(IllegalArgumentException.class, () -> storage.load(xmlFile));
        assertThrows(IllegalArgumentException.class, () -> storage.save(xmlFile, List.of()));
    }

    static Stream<Arguments> invalidEntityCases() {
        Member validMember = new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12));
        return Stream.of(
                Arguments.of(new Member("123", "Olena Kovalenko", LocalDate.of(1995, 3, 12)), "taxId"),
                Arguments.of(new Member("1000000001", "A", LocalDate.of(1995, 3, 12)), "fullName"),
                Arguments.of(new Member("1000000001", "Olena Kovalenko", LocalDate.of(2099, 1, 1)), "birthDate"),
                Arguments.of(MembershipPass.of("BAD", validMember, "VIP", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), 1000.0), "passCode"),
                Arguments.of(MembershipPass.of("PASS-101", validMember, "UNKNOWN", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), 1000.0), "type"),
                Arguments.of(MembershipPass.of("PASS-101", validMember, "VIP", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), -50.0), "price"),
                Arguments.of(MembershipPass.of("PASS-101", validMember, "VIP", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), 250000.0), "price"),
                Arguments.of(MembershipPass.of("PASS-101", null, "VIP", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), 1000.0), "member")
        );
    }

    @ParameterizedTest(name = "Invalid field [{1}] is caught by Jakarta Validation")
    @MethodSource("invalidEntityCases")
    @DisplayName("Standard validation annotations catch invalid field values")
    void standardAnnotationsCatchInvalidFields(Object entity, String expectedField) {
        Set<ConstraintViolation<Object>> violations = validator.validate(entity);
        assertFalse(violations.isEmpty(), "Expected validation violations for field: " + expectedField);
        boolean hasExpectedField = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(expectedField));
        assertTrue(hasExpectedField, "Expected violation on property '" + expectedField + "', got: " + violations);
    }

    @Test
    @DisplayName("Custom @ValidPassDates passes when endDate is after startDate")
    void customPassDatesAnnotationPassesForValidDates() {
        Member member = new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12));
        MembershipPass validPass = MembershipPass.of(
                "PASS-101", member, "STANDARD",
                LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 2), 1500.0
        );

        Set<ConstraintViolation<MembershipPass>> violations = validator.validate(validPass);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Custom @ValidPassDates fails when endDate is before or equal to startDate")
    void customPassDatesAnnotationFailsForInvalidDates() {
        Member member = new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12));
        MembershipPass invalidPass = MembershipPass.of(
                "PASS-101", member, "STANDARD",
                LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 1), 1500.0
        );

        Set<ConstraintViolation<MembershipPass>> violations = validator.validate(invalidPass);
        assertEquals(1, violations.size());
    }

    @Test
    @DisplayName("DataLoader stores only valid records and records all rejected ones")
    void dataLoaderFiltersInvalidRecords(@TempDir Path tempDir) throws IOException {
        FileStorage<Member> storage = new FileStorage<>(Member.class);
        Path file = tempDir.resolve("mixed_members.json");

        List<Member> mixed = List.of(
                new Member("1000000001", "Valid One", LocalDate.of(1995, 3, 12)),
                new Member("bad", "X", LocalDate.of(2099, 1, 1)),
                new Member("1000000002", "Valid Two", LocalDate.of(1998, 6, 20))
        );
        storage.save(file, mixed);

        MemberRepository repo = new MemberRepository();
        DataLoader loader = new DataLoader(validator);
        LoadResult result = loader.load(file, storage, repo);

        assertEquals(3, result.read());
        assertEquals(2, result.added());
        assertEquals(2, repo.findAll().size());
        assertEquals(3, result.rejectedCount());
    }

    @Test
    @DisplayName("DataLoader records duplicate identity in rejected list without throwing")
    void dataLoaderHandlesDuplicateIdentityGracefully(@TempDir Path tempDir) throws IOException {
        FileStorage<Member> storage = new FileStorage<>(Member.class);
        Path file = tempDir.resolve("duplicates.yaml");

        List<Member> items = List.of(
                new Member("1000000001", "Olena Kovalenko", LocalDate.of(1995, 3, 12)),
                new Member("1000000001", "Olena Duplicate", LocalDate.of(1995, 3, 12))
        );
        storage.save(file, items);

        MemberRepository repo = new MemberRepository();
        DataLoader loader = new DataLoader(validator);
        LoadResult result = loader.load(file, storage, repo);

        assertEquals(2, result.read());
        assertEquals(1, result.added());
        assertEquals(1, result.rejectedCount());
        assertEquals("identity", result.rejected().get(0).field());
    }

    @Test
    @DisplayName("Malformed and non-existent files do not crash DataLoader")
    void malformedAndMissingFilesDoNotCrashLoader(@TempDir Path tempDir) throws IOException {
        FileStorage<Member> storage = new FileStorage<>(Member.class);
        MemberRepository repo = new MemberRepository();
        DataLoader loader = new DataLoader(validator);

        Path brokenFile = tempDir.resolve("broken.json");
        Files.writeString(brokenFile, "[ { \"taxId\": \"1000000001\" ");

        Path missingFile = tempDir.resolve("does_not_exist.yaml");

        LoadResult brokenResult = assertDoesNotThrow(() -> loader.load(brokenFile, storage, repo));
        LoadResult missingResult = assertDoesNotThrow(() -> loader.load(missingFile, storage, repo));

        assertEquals(0, brokenResult.added());
        assertEquals(1, brokenResult.rejectedCount());
        assertEquals("file", brokenResult.rejected().get(0).field());

        assertEquals(0, missingResult.added());
        assertEquals(1, missingResult.rejectedCount());
        assertEquals("file", missingResult.rejected().get(0).field());
    }

    @Test
    @DisplayName("Missing key in AppConfig throws exception containing the key name")
    void missingPropertyKeyThrowsExceptionWithKeyName() {
        Properties props = new Properties();
        props.setProperty("existing.key", "data/file.json");
        AppConfig config = new AppConfig(props);

        String missingKey = "data.nonexistent.path";
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> config.getRequiredPath(missingKey)
        );
        assertTrue(ex.getMessage().contains(missingKey), "Exception message must contain missing key name");
    }
}