package datasource;

import DelfinenSwimTypes.Discipline;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import position.AthleteMember;
import position.Member;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FileHandlerTest {

    @Test
    void extraDisciplinesSurviveReloadWithoutChangingPrimaryResults() throws Exception {
        LocalDate date = LocalDate.of(2026, 11, 20);
        AthleteMember athlete = new AthleteMember(1, "Anna",
                LocalDate.of(2000, 1, 1), "Testvej 1", "anna@example.com",
                12345678, true, Discipline.CRAWL, 0, 6500, date, 6400);
        athlete.addDiscipline(Discipline.BUTTERFLY);
        athlete.addDiscipline(Discipline.BACKSTROKE);
        athlete.registerPayment();
        Member recreational = new Member(2, "Bo", LocalDate.of(2000, 1, 1),
                "Testvej 2", "bo@example.com", 23456789, true,
                Discipline.BREASTSTROKE, 0);
        recreational.addDiscipline(Discipline.CRAWL);
        Member passive = new Member(3, "Clara", LocalDate.of(2000, 1, 1),
                "Testvej 3", "clara@example.com", 34567890, false, null, 0);

        FileHandler handler = new FileHandler(TEST_FILE);
        handler.saveMembers(List.of(athlete, recreational, passive));
        // To gennemløb sikrer, at rækkefølgen også bevares ved næste gemning.
        for (int i = 0; i < 2; i++) {
            List<Member> members = handler.loadMembers();
            assertEquals(0, handler.getSkippedLineCount());
            assertEquals(3, members.size());
            AthleteMember loaded = assertInstanceOf(AthleteMember.class, members.get(0));
            assertEquals(List.of(Discipline.CRAWL, Discipline.BUTTERFLY, Discipline.BACKSTROKE),
                    List.copyOf(loaded.getDisciplines()));
            assertEquals(Discipline.CRAWL, loaded.getDiscipline());
            assertEquals(6500, loaded.getTrainingResult());
            assertEquals(date, loaded.getTrainingDate());
            assertEquals(6400, loaded.getCompetitionResult());
            assertTrue(loaded.isPaid());
            assertFalse(loaded.isActiveInDiscipline(Discipline.BUTTERFLY));
            assertEquals(List.of(Discipline.BREASTSTROKE, Discipline.CRAWL),
                    List.copyOf(members.get(1).getDisciplines()));
            assertTrue(members.get(2).getDisciplines().isEmpty());
            handler.saveMembers(members);
        }
    }

    private static final String TEST_FILE = "test-members.csv";

    @AfterEach
    void deleteTestFile() {
        new File(TEST_FILE).delete();
    }

    @Test
    void legacyMembersLoadAndSaveInCurrentFormat()
            throws FileNotFoundException, UnsupportedEncodingException {
        FileHandler fileHandler = new FileHandler(TEST_FILE);
        try (PrintStream out = new PrintStream(new File(TEST_FILE), "UTF-8")) {
            out.println("iD;name;birthDate;address;email;phone;isActive;discipline;priceForMembership;trainingResult;trainingDate;competitionResult");
            out.println("1;Asker;1997-12-12;Kongensgade 1;Asker12@hotmail.com;78958900;true;CRAWL;1600;;;");
            out.println("2;Jens;1997-05-12;Amagerbrogade 1;Jens2@hotmail.com;23556700;true;BUTTERFLY;1600;10;2026-11-20;20");
        }

        List<Member> members = fileHandler.loadMembers();
        assertEquals(0, fileHandler.getSkippedLineCount());
        assertEquals(2, members.size());
        assertFalse(members.get(0).isPaid());
        assertFalse(members.get(1).isPaid());
        assertEquals(10, ((AthleteMember) members.get(1)).getTrainingResult());

        members.get(0).registerPayment();
        fileHandler.saveMembers(members);
        List<Member> reloaded = fileHandler.loadMembers();
        assertEquals(0, fileHandler.getSkippedLineCount());
        assertEquals(2, reloaded.size());
        assertTrue(reloaded.get(0).isPaid());
        assertFalse(reloaded.get(1).isPaid());
    }

    @Test
    void savedMembersCanBeLoadedAgain()
            throws FileNotFoundException, UnsupportedEncodingException {

        // Arrange:
        FileHandler fileHandler = new FileHandler(TEST_FILE);
        List<Member> members = new ArrayList<>();

        LocalDate trainingDate = LocalDate.of(2026, 11, 20);

        Member member1 = new Member(1, "Asker", LocalDate.of(1997, 12, 12), "Kongensgade 1", "Asker12@hotmail.com", 78958900, true, Discipline.CRAWL, 1600);
        Member member2 = new Member(2, "Bo", LocalDate.of(1997, 12, 10), "Dronningegade 1", "Bobo@hotmail.com", 20445566, false, null, 500);
        Member member3 = new Member(3, "Maiken", LocalDate.of(2000, 12, 12), "Nørrebro 1", "Maik12en@hotmail.com", 23068900, false, null, 500);
        Member member4 = new AthleteMember(49, "Jens", LocalDate.of(1997, 5, 12), "Amagerbrogade 1", "Jens2@hotmail.com", 23556700, true, Discipline.BUTTERFLY, 1600, 10, trainingDate, 20);

        members.add(member1);
        members.add(member2);
        members.add(member3);
        members.add(member4);

        // Act:
        fileHandler.saveMembers(members);
        List<Member> loadedMembers = fileHandler.loadMembers();

        // Assert:
        assertEquals(4, loadedMembers.size());

        Member loadedFirst = loadedMembers.get(0);
        assertEquals(1, loadedFirst.getiD());
        assertEquals("Asker", loadedFirst.getName());
        assertEquals(LocalDate.of(1997, 12, 12), loadedFirst.birthDate());
        assertEquals("Kongensgade 1", loadedFirst.getAddress());
        assertEquals("Asker12@hotmail.com", loadedFirst.getEmail());
        assertEquals(78958900, loadedFirst.getPhone());
        assertEquals(true, loadedFirst.isActive());
        assertEquals(Discipline.CRAWL, loadedFirst.getDiscipline());
        assertEquals(1600, loadedFirst.getPriceForMembership());

        Member loadedSecond = loadedMembers.get(1);
        assertEquals(2, loadedSecond.getiD());
        assertEquals("Bo", loadedSecond.getName());
        assertEquals(LocalDate.of(1997, 12, 10), loadedSecond.birthDate());
        assertEquals("Dronningegade 1", loadedSecond.getAddress());
        assertEquals("Bobo@hotmail.com", loadedSecond.getEmail());
        assertEquals(20445566, loadedSecond.getPhone());
        assertEquals(false, loadedSecond.isActive());
        assertNull(loadedSecond.getDiscipline());
        assertNull(loadedSecond.getActivityType());
        assertEquals(500, loadedSecond.getPriceForMembership());

        Member loadedThird = loadedMembers.get(2);
        assertEquals(3, loadedThird.getiD());
        assertEquals("Maiken", loadedThird.getName());
        assertEquals(LocalDate.of(2000, 12, 12), loadedThird.birthDate());
        assertEquals("Nørrebro 1", loadedThird.getAddress());
        assertEquals("Maik12en@hotmail.com", loadedThird.getEmail());
        assertEquals(23068900, loadedThird.getPhone());
        assertEquals(false, loadedThird.isActive());
        assertNull(loadedThird.getDiscipline());
        assertNull(loadedThird.getActivityType());
        assertEquals(500, loadedThird.getPriceForMembership());

        AthleteMember loadedFourth = (AthleteMember) loadedMembers.get(3);
        assertEquals(49, loadedFourth.getiD());
        assertEquals("Jens", loadedFourth.getName());
        assertEquals(LocalDate.of(1997, 5, 12), loadedFourth.birthDate());
        assertEquals("Amagerbrogade 1", loadedFourth.getAddress());
        assertEquals("Jens2@hotmail.com", loadedFourth.getEmail());
        assertEquals(23556700, loadedFourth.getPhone());
        assertEquals(true, loadedFourth.isActive());
        assertEquals(Discipline.BUTTERFLY, loadedFourth.getDiscipline());
        assertEquals(1600, loadedFourth.getPriceForMembership());
        assertEquals(10, loadedFourth.getTrainingResult());
        assertEquals(trainingDate, loadedFourth.getTrainingDate());
        assertEquals(20, loadedFourth.getCompetitionResult());
    }

    @Test
    void savedEmptyListLoadAsEmpty()
            throws FileNotFoundException, UnsupportedEncodingException {

        // Arrange:
        FileHandler fileHandler = new FileHandler(TEST_FILE);
        List<Member> members = new ArrayList<>();

        // Act:
        fileHandler.saveMembers(members);
        List<Member> loadedMembers = fileHandler.loadMembers();

        // Assert:
        assertNotNull(loadedMembers);
        assertTrue(loadedMembers.isEmpty());
    }

    @Test
    void loadingMissingFileThrowsException() {
        // Arrange:
        FileHandler fileHandler = new FileHandler(TEST_FILE);
        new File(TEST_FILE).delete();

        // Act & Assert:
        assertThrows(FileNotFoundException.class, () -> fileHandler.loadMembers());
    }

    @Test
    void brokenLinesAreSkippedAndCounted()
            throws FileNotFoundException, UnsupportedEncodingException {

        // Arrange:
        FileHandler fileHandler = new FileHandler(TEST_FILE);
        PrintStream out = new PrintStream(new File(TEST_FILE), "UTF-8");
        out.println("iD;name;birthDate;address;email;phone;isActive;discipline;priceForMembership;trainingResult;trainingDate;competitionResult;paid");

        out.println("1;Asker;1997-12-12;Kongensgade 1;Asker12@hotmail.com;78958900;true;CRAWL;1500;;;;false");
        out.println("2;Bo;1997-12-10;Dronningegade 1;Bobo@hotmail.com;20445566;false;BACKSTROKE;500;;;;false");
        out.println("3;Maiken;2000-12-12;Nørrebro 1;Maik12en@hotmail.com;23068900;false;BACKSTROKE;500;;;;false");
        out.println("4;Jens;1997-05-12;Amagerbrogade 1;Jens2@hotmail.com;23556700;true;BUTTERFLY;2000;10;2026-11-20;20;true");

        out.println("IKKE_ET_TAL;Bo;1997-12-10;Dronningegade 1;Bobo@hotmail.com;20445566;false;BACKSTROKE;500;;;;false");
        out.println("3;Maiken;ugyldig-dato");

        out.close();

        // Act:
        List<Member> loadedMembers = fileHandler.loadMembers();

        // Assert:
        assertEquals(4, loadedMembers.size());
        assertEquals(1, loadedMembers.get(0).getiD());
        assertEquals(2, loadedMembers.get(1).getiD());
        assertEquals(3, loadedMembers.get(2).getiD());
        assertEquals(4, loadedMembers.get(3).getiD());
        assertEquals(2, fileHandler.getSkippedLineCount());
    }
    @Test
    void duplicateMemberNumbersAreSkippedAndCounted() throws FileNotFoundException, UnsupportedEncodingException {

        // Arrange
        FileHandler fileHandler = new FileHandler(TEST_FILE);

        Member firstMember = new Member(1, "Anna", LocalDate.of(2000, 1, 1), "Testvej 1", "anna@example.com", 12345678, true, Discipline.CRAWL, 0);
        Member duplicateMember = new Member(1, "Bo", LocalDate.of(1990, 1, 1), "Testvej 2", "bo@example.com", 23456789, true, Discipline.CRAWL, 0);

        fileHandler.saveMembers(List.of(firstMember, duplicateMember));

        // Act
        List<Member> loadedMembers = fileHandler.loadMembers();

        // Assert
        assertEquals(1, loadedMembers.size());
        assertEquals(1, loadedMembers.get(0).getiD());
        assertEquals("Anna", loadedMembers.get(0).getName());
        assertEquals(1, fileHandler.getSkippedLineCount());
    }
}
