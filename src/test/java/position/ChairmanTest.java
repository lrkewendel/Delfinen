package position;

import DelfinenSwimTypes.Discipline;
import datasource.FileHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChairmanTest {
    @TempDir
    Path directory;

    private Member createMember(Chairman chairman, String name) {
        return chairman.creatMember(name, LocalDate.of(2000, 1, 1),
                "Testvej 1", "test@example.com", 12345678, true,
                Discipline.CRAWL, 0, ActivityType.RECREATIONAL);
    }

    @Test
    void assignsSequentialNumbersAndDoesNotCountInvalidMembers() {
        Chairman chairman = new Chairman();
        assertEquals(1, createMember(chairman, "Anna").getiD());
        assertThrows(IllegalArgumentException.class, () -> createMember(chairman, ""));
        assertEquals(2, createMember(chairman, "Bo").getiD());
    }

    @Test
    void continuesFromHighestSavedNumberAfterRestart() throws Exception {
        FileHandler fileHandler = new FileHandler(directory.resolve("members.csv").toString());
        Member high = new Member(8, "Anna", LocalDate.of(2000, 1, 1),
                "Testvej 1", "anna@example.com", 12345678, true, Discipline.CRAWL, 0);
        Member low = new Member(2, "Bo", LocalDate.of(2000, 1, 1),
                "Testvej 2", "bo@example.com", 23456789, true, Discipline.CRAWL, 0);
        fileHandler.saveMembers(List.of(high, low));

        Chairman chairman = new Chairman();
        chairman.loadMembers(fileHandler.loadMembers());
        assertEquals(9, createMember(chairman, "Clara").getiD());
        fileHandler.saveMembers(chairman.getListOfMembers());

        Chairman restarted = new Chairman();
        restarted.loadMembers(fileHandler.loadMembers());
        assertEquals(3, restarted.getListOfMembers().size());
        assertEquals("Anna", restarted.getListOfMembers().get(0).getName());
        assertEquals(10, createMember(restarted, "Dorte").getiD());
    }
}
