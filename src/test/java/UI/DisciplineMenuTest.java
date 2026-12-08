package UI;

import DelfinenSwimTypes.Discipline;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class DisciplineMenuTest {
    @Test
    void selectsMultipleDisciplinesAndRejectsEmptyInvalidAndDuplicateChoices() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner("0\n9\nhej\n2\n1\n2\n3\n4\n0\n");
             PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            assertEquals(List.of(Discipline.CRAWL, Discipline.BUTTERFLY,
                            Discipline.BACKSTROKE, Discipline.BREASTSTROKE),
                    UserInterface.readDisciplines(scanner, out));
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Du skal vælge mindst én disciplin."));
        assertTrue(output.contains("Du skal vælge et tal fra 0 til 4."));
        assertTrue(output.contains("Den disciplin er allerede valgt."));
    }

    @Test
    void canStillSelectJustOneDiscipline() {
        try (Scanner scanner = new Scanner("1\n0\n");
             PrintStream out = new PrintStream(new ByteArrayOutputStream())) {
            assertEquals(List.of(Discipline.BUTTERFLY),
                    UserInterface.readDisciplines(scanner, out));
        }
    }
}
