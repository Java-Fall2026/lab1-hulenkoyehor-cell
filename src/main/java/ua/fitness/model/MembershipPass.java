package ua.fitness.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import ua.fitness.validation.ValidPassDates;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Domain entity representing a fitness club membership pass.
 */
@ValidPassDates
public class MembershipPass implements Comparable<MembershipPass> {

    @NotBlank(message = "Код абонемента не може бути порожнім")
    @Pattern(regexp = "PASS-\\d{3,6}", message = "Код абонемента має відповідати формату PASS-XXX (від 3 до 6 цифр)")
    private String passCode;

    @NotNull(message = "Власник абонемента є обов'язковим")
    @Valid
    private Member member;

    @NotBlank(message = "Тип абонемента не може бути порожнім")
    @Pattern(regexp = "STANDARD|PREMIUM|VIP", message = "Тип абонемента має бути одним із: STANDARD, PREMIUM, VIP")
    private String type;

    @NotNull(message = "Дата початку дії є обов'язковою")
    private LocalDate startDate;

    @NotNull(message = "Дата завершення дії є обов'язковою")
    private LocalDate endDate;

    @Positive(message = "Ціна абонемента має бути більшою за 0")
    @DecimalMax(value = "100000.0", message = "Ціна абонемента не може перевищувати 100000.00 грн")
    private double price;

    /**
     * Default constructor required for Jackson deserialization.
     */
    public MembershipPass() {
    }

    public MembershipPass(String passCode, Member member, String type, LocalDate startDate, LocalDate endDate, double price) {
        this.passCode = passCode;
        this.member = member;
        this.type = type != null ? type.trim().toUpperCase() : null;
        this.startDate = startDate;
        this.endDate = endDate;
        this.price = price;
    }

    public static MembershipPass of(String passCode, Member member, String type, LocalDate startDate, LocalDate endDate, double price) {
        return new MembershipPass(passCode, member, type, startDate, endDate, price);
    }

    public String getPassCode() {
        return passCode;
    }

    public void setPassCode(String passCode) {
        this.passCode = passCode;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type != null ? type.trim().toUpperCase() : null;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public int compareTo(MembershipPass other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare MembershipPass with null");
        }
        if (Objects.equals(this.passCode, other.passCode)) return 0;
        if (this.passCode == null) return -1;
        if (other.passCode == null) return 1;
        return this.passCode.compareTo(other.passCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MembershipPass that)) return false;
        return Objects.equals(passCode, that.passCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passCode);
    }

    @Override
    public String toString() {
        return "MembershipPass{passCode='" + passCode + "', type='" + type + "', price=" + price + "}";
    }
}