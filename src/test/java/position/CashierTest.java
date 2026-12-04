package position;

import DelfinenSwimTypes.Discipline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class CashierTest {

    private Member member;
    private Cashier cashier;

    @BeforeEach
    void setUp() {
        member = new Member(1, "Test", LocalDate.of(2000, 1, 1), "Test 1", "test@test.dk", 12345678, true, Discipline.CRAWL, 0);
        cashier = new Cashier();
    }

    @Test
    void newMemberHasNotPaid() {
        // Arrange: medlem i setup

        // Act
        boolean actualPaid = member.isPaid();

        // Assert
        assertFalse(actualPaid);
    }

    @Test
    void registeringPaymentMarksMemberAsPaid() {
        // Arrange:  oprettet i setup

        // Act
        cashier.managePayment(member);

        // Assert
        assertTrue(member.isPaid());
    }

    @Test
    void emptyMemberListGivesZeroExpectedIncome() {
        // Arrange
        List<Member> members = List.of();
        LocalDate date = LocalDate.of(2026, 12, 4);

        // Act
        int actualIncome = cashier.calculateExpectedAnnualIncome(members, date);

        // Assert
        assertEquals(0, actualIncome);
    }

    @Test
    void expectedIncomeIncludesAllFourFees() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 4);

        Member junior = new Member(1, "Anna", LocalDate.of(2010, 1, 1), "Testvej 1", "anna@example.com", 12345678, true, Discipline.CRAWL, 0);
        Member senior = new Member(2, "Bo", LocalDate.of(1990, 1, 1), "Testvej 2", "bo@example.com", 23456789, true, Discipline.CRAWL, 0);
        Member discountedSenior = new Member(3, "Clara", LocalDate.of(1960, 1, 1), "Testvej 3", "clara@example.com", 34567890, true, Discipline.CRAWL, 0);
        Member passive = new Member(4, "David", LocalDate.of(1990, 1, 1), "Testvej 4", "david@example.com", 45678901, false, Discipline.CRAWL, 0);

        List<Member> members = List.of(junior, senior, discountedSenior, passive);

        // Act
        int actualIncome = cashier.calculateExpectedAnnualIncome(members, date);

        // Assert
        assertEquals(4300, actualIncome);
    }

    @Test
    void expectedIncomeIncludesBothPaidAndUnpaidMembers() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 4);

        Member paidMember = new Member(1, "Anna", LocalDate.of(1990, 1, 1), "Testvej 1", "anna@example.com", 12345678, true, Discipline.CRAWL, 0);
        Member unpaidMember = new Member(2, "Bo", LocalDate.of(1995, 1, 1), "Testvej 2", "bo@example.com", 23456789, false, Discipline.CRAWL, 0);

        paidMember.registerPayment();
        List<Member> members = List.of(paidMember, unpaidMember);

        // Act
        int actualIncome = cashier.calculateExpectedAnnualIncome(members, date);

        // Assert
        assertEquals(2100, actualIncome);
    }
    @Test
    void emptyMemberListGivesEmptyArrearsList() {
        // Arrange
        List<Member> members = List.of();

        // Act
        List<Member> actualMembers = cashier.getMembersInArrears(members);

        // Assert
        assertTrue(actualMembers.isEmpty());
    }

    @Test
    void paidMembersAreNotIncludedInArrearsList() {
        // Arrange
        member.registerPayment();
        List<Member> members = List.of(member);

        // Act
        List<Member> actualMembers = cashier.getMembersInArrears(members);

        // Assert
        assertTrue(actualMembers.isEmpty());
    }

    @Test
    void onlyUnpaidMembersAreIncludedInArrearsList() {
        // Arrange
        Member paidMember = new Member(2, "Anna", LocalDate.of(1990, 1, 1), "Testvej 2", "anna@example.com", 23456789, true, Discipline.CRAWL, 0);
        paidMember.registerPayment();
        List<Member> members = List.of(member, paidMember);

        // Act
        List<Member> actualMembers = cashier.getMembersInArrears(members);

        // Assert
        assertEquals(List.of(member), actualMembers);
    }

    @Test
    void memberDisappearsFromArrearsListAfterPayment() {
        // Arrange
        List<Member> members = List.of(member);

        // Act
        cashier.managePayment(member);
        List<Member> actualMembers = cashier.getMembersInArrears(members);

        // Assert
        assertTrue(actualMembers.isEmpty());
    }
}
