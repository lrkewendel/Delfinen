package position;

import DelfinenSwimTypes.Discipline;
import UI.UserInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MemberTest {
    @Test
    void extraDisciplinesPreservePrimaryAndIgnoreDuplicates() {
        youngMember.addDiscipline(Discipline.BUTTERFLY);
        youngMember.addDiscipline(Discipline.CRAWL);

        assertEquals(List.of(Discipline.CRAWL, Discipline.BUTTERFLY),
                List.copyOf(youngMember.getDisciplines()));
        assertEquals(Discipline.CRAWL, youngMember.getDiscipline());
        assertThrows(UnsupportedOperationException.class,
                () -> youngMember.getDisciplines().clear());
        assertThrows(IllegalArgumentException.class,
                () -> youngMember.addDiscipline(null));
    }

    @Test
    void passiveMembersCannotHaveExtraDisciplines() {
        assertTrue(passiveAdultMember.getDisciplines().isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> passiveAdultMember.addDiscipline(Discipline.BUTTERFLY));
    }

    private Member youngMember;
    private Member olderMember;
    private Member passiveYoungMember;
    private Member passiveAdultMember;
    private Member passiveOlderMember;
    private AthleteMember competitiveMember;

    @BeforeEach
    void setUp() {
        youngMember = new Member(18,"Ung aktiv", LocalDate.of(2008, 11, 22), "Testvej 1", "ung@example.com", 12345678, true, Discipline.CRAWL,0);

        olderMember = new Member(60,"Ældre aktiv", LocalDate.of(1966, 11, 22), "Testvej 2", "ældre@example.com", 12345678, true, Discipline.CRAWL,0);

        passiveYoungMember = new Member(17,"Ung passiv", LocalDate.of(2009, 11, 22), "Testvej 3", "passivung@example.com", 12345678, false, Discipline.CRAWL,0);

        passiveAdultMember = new Member(30,"Voksen passiv", LocalDate.of(1996, 11, 22), "Testvej 4", "passivvoksen@example.com", 12345678, false, Discipline.CRAWL,0);

        passiveOlderMember = new Member(60,"Ældre passiv", LocalDate.of(1966, 11, 22), "Testvej 5", "passivældre@example.com", 12345678, false, Discipline.CRAWL,0);

        competitiveMember = new AthleteMember(20, "Konkurrence Test", LocalDate.of(2000, 1, 1), "Testvej 6", "konkurrence@example.com", 12345678, true, Discipline.CRAWL, 0, 0, null, 0);
    }

    @Test
    void passiveMemberUnder18Pays500() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 22);

        // Act
        int actualFee = passiveYoungMember.calculateFee(date);

        // Assert
        assertEquals(500, actualFee);
    }

    @Test
    void passiveMemberBetween18And59Pays500() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 22);

        // Act
        int actualFee = passiveAdultMember.calculateFee(date);

        // Assert
        assertEquals(500, actualFee);
    }

    @Test
    void passiveMemberAt60Pays500() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 22);

        // Act
        int actualFee = passiveOlderMember.calculateFee(date);

        // Assert
        assertEquals(500, actualFee);
    }

    @Test
    void activeMemberDayBeforeEighteenthBirthdayPays1000() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 21);

        // Act
        int actualFee = youngMember.calculateFee(date);

        // Assert
        assertEquals(1000, actualFee);
    }

    @Test
    void activeMemberOnEighteenthBirthdayPays1600() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 22);

        // Act
        int actualFee = youngMember.calculateFee(date);

        // Assert
        assertEquals(1600, actualFee);
    }

    @Test
    void activeMemberDayBeforeSixtiethBirthdayPays1600() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 21);

        // Act
        int actualFee = olderMember.calculateFee(date);

        // Assert
        assertEquals(1600, actualFee);
    }

    @Test
    void activeMemberOnSixtiethBirthdayPays1200() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 22);

        // Act
        int actualFee = olderMember.calculateFee(date);

        // Assert
        assertEquals(1200, actualFee);
    }

    @Test
    void futureBirthDateIsRejected() {
        // Arrange
        LocalDate futureBirthDate = LocalDate.now().plusDays(1);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> new Member(0,"Test", futureBirthDate, "Testvej 1", "test@example.com", 12345678, true, Discipline.BUTTERFLY,0));
    }
    private String getOverviewOutput(List<Member> members) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            UserInterface.printMembers(members, out);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void overviewShowsMessageWhenNoMembersExist() {
        String output = getOverviewOutput(List.of());

        assertEquals("Der er ingen medlemmer endnu", output.strip());
    }

    @Test
    void overviewShowsMemberDetailsAndCorrectStatus() {
// Arrange
        List<Member> members = List.of(youngMember, passiveAdultMember, competitiveMember);
        String youngAgeGroup = youngMember.getAge() < 18 ? "Junior" : "Senior";

        // Act
        String output = getOverviewOutput(members);
        List<String> rows = output.lines().map(line -> line.strip().replaceAll("\\s+", " ")).toList();

        // Assert
        assertTrue(rows.contains("ID Navn Alder Aldersgruppe Medlemskab Aktivitetsform Telefon E-mail"));
        assertEquals(1, rows.stream().filter(row -> row.equals("18 Ung aktiv " + youngMember.getAge() + " " + youngAgeGroup + " Aktiv Motionist 12345678 ung@example.com")).count());
        assertEquals(1, rows.stream().filter(row -> row.equals("30 Voksen passiv " + passiveAdultMember.getAge() + " Senior Passiv -" + " 12345678 passivvoksen@example.com")).count());
        assertEquals(1, rows.stream().filter(row -> row.equals("20 Konkurrence Test " + competitiveMember.getAge() + " Senior Aktiv Konkurrencesvømmer" + " 12345678 konkurrence@example.com")).count());
    }

    @Test
    void overviewShowsHeadingAndTotalNumberOfMembers() {
        String output = getOverviewOutput(List.of(youngMember, passiveAdultMember));

        assertTrue(output.contains("Medlemsoversigt:"));
        assertTrue(output.strip().endsWith("Antal medlemmer: 2"));
    }

}
