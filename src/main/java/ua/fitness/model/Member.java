package ua.fitness.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain entity representing a fitness club member.
 */
public class Member implements Comparable<Member> {

    @NotBlank(message = "РНОКПП не може бути порожнім")
    @Pattern(regexp = "\\d{10}", message = "РНОКПП має складатися рівно з 10 цифр")
    private String taxId;

    @NotBlank(message = "ПІБ клієнта не може бути порожнім")
    @Size(min = 2, max = 100, message = "ПІБ клієнта має містити від 2 до 100 символів")
    private String fullName;

    @NotNull(message = "Дата народження є обов'язковою")
    @Past(message = "Дата народження має бути в минулому")
    private LocalDate birthDate;

    /**
     * Default constructor required for Jackson deserialization.
     */
    public Member() {
    }

    public Member(String taxId, String fullName, LocalDate birthDate) {
        this.taxId = taxId;
        this.fullName = fullName;
        this.birthDate = birthDate;
    }

    public String getTaxId() {
        return taxId;
    }

    public void setTaxId(String taxId) {
        this.taxId = taxId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    @Override
    public int compareTo(Member other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare Member with null");
        }
        return ComparatorSafe.compareStrings(this.taxId, other.taxId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member member)) return false;
        return Objects.equals(taxId, member.taxId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxId);
    }

    @Override
    public String toString() {
        return "Member{taxId='" + taxId + "', fullName='" + fullName + "', birthDate=" + birthDate + "}";
    }

    private static final class ComparatorSafe {
        private static int compareStrings(String a, String b) {
            if (a == b) return 0;
            if (a == null) return -1;
            if (b == null) return 1;
            return a.compareTo(b);
        }
    }
}