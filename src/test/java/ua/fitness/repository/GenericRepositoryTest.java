package ua.fitness.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.fitness.model.LockerRecord;
import ua.fitness.model.Member;
import ua.fitness.model.Trainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {

    private GenericRepository<Member> memberRepository;

    @BeforeEach
    void setUp() {
        memberRepository = new GenericRepository<>(Member.class, Member::getTaxId);
    }

    @Test
    @DisplayName("add and findByIdentity should store and return the added entity")
    void addAndFindByIdentitySuccess() {
        Member member = new Member("1112223334", "Ivan Petrenko", LocalDate.of(1995, 4, 12));
        memberRepository.add(member);

        Optional<Member> found = memberRepository.findByIdentity("1112223334");
        assertTrue(found.isPresent());
        assertEquals(member, found.get());
    }

    @Test
    @DisplayName("findByIdentity should return empty Optional when identity does not exist")
    void findByIdentityMissingReturnsEmpty() {
        Optional<Member> found = memberRepository.findByIdentity("9999999999");
        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("Duplicate add should throw DuplicateIdentityException containing type name and identity")
    void duplicateAddThrowsException() {
        Member first = new Member("1112223334", "Ivan Petrenko", LocalDate.of(1995, 4, 12));
        Member duplicate = new Member("1112223334", "Other Name", LocalDate.of(1990, 1, 1));

        memberRepository.add(first);

        DuplicateIdentityException ex = assertThrows(
                DuplicateIdentityException.class,
                () -> memberRepository.add(duplicate)
        );
        assertTrue(ex.getMessage().contains("Member"));
        assertTrue(ex.getMessage().contains("1112223334"));
    }

    @Test
    @DisplayName("addIfAbsent should return false and keep size unchanged when identity exists")
    void addIfAbsentDuplicateReturnsFalse() {
        Member first = new Member("1112223334", "Ivan Petrenko", LocalDate.of(1995, 4, 12));
        Member duplicate = new Member("1112223334", "Other Name", LocalDate.of(1990, 1, 1));

        assertTrue(memberRepository.addIfAbsent(first));
        assertFalse(memberRepository.addIfAbsent(duplicate));
        assertEquals(1, memberRepository.size());
    }

    @Test
    @DisplayName("removeByIdentity should return true for existing and false for missing identity")
    void removeByIdentityExistingAndMissing() {
        Member member = new Member("1112223334", "Ivan Petrenko", LocalDate.of(1995, 4, 12));
        memberRepository.add(member);

        assertTrue(memberRepository.removeByIdentity("1112223334"));
        assertEquals(0, memberRepository.size());
        assertFalse(memberRepository.removeByIdentity("1112223334"));
    }

    @Test
    @DisplayName("Attempting to modify the list returned by findAll must not alter repository state")
    void findAllReturnsUnmodifiableList() {
        memberRepository.add(new Member("1112223334", "Ivan Petrenko", LocalDate.of(1995, 4, 12)));
        List<Member> snapshot = memberRepository.findAll();

        assertThrows(UnsupportedOperationException.class, () ->
                snapshot.add(new Member("5556667778", "Olena Koval", LocalDate.of(1998, 7, 20)))
        );
        assertEquals(1, memberRepository.size());
    }

    @Test
    @DisplayName("GenericRepository should work with multiple distinct types including mutable classes and records")
    void repositoryWorksWithMultipleTypes() {
        GenericRepository<Trainer> trainerRepo =
                new GenericRepository<>(Trainer.class, Trainer::getTrainerId);
        GenericRepository<LockerRecord> lockerRepo =
                new GenericRepository<>(LockerRecord.class, LockerRecord::lockerNumber);

        Member member = new Member("1112223334", "Ivan Petrenko", LocalDate.of(1995, 4, 12));
        Trainer trainer = new Trainer("TR-10", "Oleh Melnyk", "gym");
        LockerRecord locker = new LockerRecord("L-05", "VIP Zone");

        memberRepository.add(member);
        trainerRepo.add(trainer);
        lockerRepo.add(locker);

        assertEquals(Optional.of(member), memberRepository.findByIdentity("1112223334"));
        assertEquals(Optional.of(trainer), trainerRepo.findByIdentity("TR-10"));
        assertEquals(Optional.of(locker), lockerRepo.findByIdentity("L-05"));
    }

    @Test
    @DisplayName("Adding null item or item with blank identity should throw IllegalArgumentException")
    void nullOrBlankIdentityThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> memberRepository.add(null));
        assertThrows(IllegalArgumentException.class, () -> {
            GenericRepository<LockerRecord> lockerRepo =
                    new GenericRepository<>(LockerRecord.class, LockerRecord::lockerNumber);
            lockerRepo.add(new LockerRecord("   ", "Main Hall"));
        });
    }
}