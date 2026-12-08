package UI;

import Competitions.Competition;
import DelfinenSwimTypes.Discipline;
import domainmodel.Controller;
import position.*;

import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.io.PrintStream;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.io.IOException;

public class UserInterface {

    private Scanner scanner;
    private Controller controller;

    public UserInterface() {
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        this.controller = new Controller();
    }

    //Starter programmet:
    public void startProgram() {
        welcomeMessage();

        try {
            controller.loadMembers();
        } catch (FileNotFoundException e) {
            System.out.println("Ingen medlemsfil fundet. Tom medlemsliste kører.");
        } catch (IOException e) {
            System.out.println("Medlemmerne kunne ikke indlæses: " + e.getMessage());
            return;
        }

        while (true) {

            System.out.println("Vælg mellem en af de følgende stillinger: ");
            System.out.println("1. | Formand | ");
            System.out.println("2. | Kasserer |");
            System.out.println("3. | Træner | ");
            System.out.println("0. | Afslut | ");

            String chosenPosition = scanner.nextLine().trim();

            switch (chosenPosition) {
                case "1" -> showChairmanMenu();
                case "2" -> showCashierMenu();
                case "3" -> showTrainerMenu();
                case "0" -> {
                    try {
                        controller.saveMembers();
                        System.out.println("Medlemmerne er gemt. Farvel!");
                        return;
                    } catch (IOException e) {
                        System.out.println("Kunne ikke gemme: " + e.getMessage());
                        System.out.println("Programmet fortsætter, så du kan prøve igen.");
                    }
                }
                default -> System.out.println("Ugyldigt input. Vælg 0, 1, 2 eller 3");
            }
        }
    }

    private void showChairmanMenu() {
        while (true) {
            System.out.println("Formand:");
            System.out.println("1. Opret medlem");
            System.out.println("2. Se medlemsoversigt");
            System.out.println("0. Tilbage til hovedmenu");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> createMember();
                case "2" -> showMembers();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Ugyldigt input. Vælg 0, 1 eller 2");
            }
        }
    }

    private void showCashierMenu() {
        while (true) {
            System.out.println("Kasserer:");
            System.out.println("1. Se kontingenter");
            System.out.println("2. Registrer betaling");
            System.out.println("3. Se samlet forventet indtægt");
            System.out.println("4. Se restanceliste");
            System.out.println("5. Se indbetalt og manglende kontingent");
            System.out.println("0. Tilbage til hovedmenu");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showMembershipFees();
                case "2" -> registerPayment();
                case "3" -> showExpectedAnnualIncome();
                case "4" -> showMembersInArrears();
                case "5" -> showPaymentOverview();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Ugyldigt input. Vælg et tal fra 0 til 5");
            }
        }
    }

    private void showTrainerMenu() {
        while (true) {
            System.out.println("Træner:");
            System.out.println("1. Se hold");
            System.out.println("2. Se medlems svømmeresultater");
            System.out.println("3. Se top 5");
            System.out.println("4. Registrer en svømmetid");
            System.out.println("5. Opret stævne");
            System.out.println("0. Tilbage til hovedmenu");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> showTeams();
                case "2" -> showAthleteResults();
                case "3" -> showTop5();
                case "4" -> registerSwimResult();
                case "5" -> registerCompetition();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Ugyldigt input. Vælg et tal fra 0 til 4.");
            }
        }
    }

    private void registerCompetition() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        try {
            controller.sortAthletes();
        } catch (FileNotFoundException e) {
            System.out.println("Medlemmer kunne ikke indlæses.");
            return;
        }

        System.out.println("Indtast svømmers iD: ");
        int iD;
        try {
            iD = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("iD skal være et tal.");
            return;
        }

        AthleteMember athleteMember = controller.findAthleteByID(iD);
        if (athleteMember == null) {
            System.out.println("Ingen konkurrencesvømmer med iD " + iD + " fundet.");
            return;
        }

        System.out.println("Du har valgt: " + athleteMember.getName() + " (Aktiv disciplin: " + athleteMember.getDiscipline() + ").");
        System.out.println("Vælg en disciplin: | BUTTERFLY | CRAWL | BACKSTROKE | BREASTSTROKE |.");
        Discipline chosenDiscipline;
        try {
            chosenDiscipline = Discipline.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Det er ikke en gyldig disciplin.");
            return;
        }

        if (!athleteMember.isActiveInDiscipline(chosenDiscipline)) {
            System.out.println("Afvist! Svømmer er ikke aktiv i den disciplin.");
            return;
        }

        try {
            System.out.println("Indtast navn på stævne: ");
            String competitionName = scanner.nextLine().trim();

            System.out.println("Indtast dato (dd-MM-yyyy): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim(), formatter);

            System.out.println("Indtast placering: ");
            int placement = Integer.parseInt(scanner.nextLine().trim());

            System.out.println("Indtast tid i hundredendedele sekund (fx 6532 for 01:05.32): ");
            int newTime = Integer.parseInt(scanner.nextLine().trim());

            int previousBest = athleteMember.getCompetitionResult();
            boolean registered = controller.registerCompetition(athleteMember, competitionName, date, chosenDiscipline, placement, newTime);

            if (registered) {
                System.out.println("Stævneresultat er registreret for " + athleteMember.getName() + ".");
                if (previousBest <= 0 || newTime < previousBest) {
                    System.out.println("Ny bedste stævnetid: " + formatTime(newTime));
                }
            } else {
                System.out.println("Stævneresultatet kunne ikke registreres. Tjek at navn, placering og tid er gyldige.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Tid og placering skal være et helt tal.");
        } catch (DateTimeParseException e) {
            System.out.println("Ugyldig dato! Brug formatet dd-MM-yyyy (fx 27-11-2026).");
        } catch (IOException e) {
            System.out.println("Resultatet er registreret i programmet, men kunne ikke gemmes i filen.");
        }
    }

    private void registerPayment() {
        System.out.println("Indtast medlemsnummer:");
        int memberId;

        try {
            memberId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Medlemsnummer skal være helt tal...");
            return;
        }
        try {
            boolean registered = controller.registerPayment(memberId);

            if (registered) {
                System.out.println("Betalingen er registreret for medlem " + memberId);
            } else {
                System.out.println("Der findes ikke et medlem med det nummer " + memberId);
            }
        } catch (IOException e) {
            System.out.println("Betalingen er registreret, men kunne ikke gemmes i filen");
        }
    }

    private void showMembersInArrears() {
        List<Member> members = controller.getMembersInArrears();
        if (members.isEmpty()) {
            System.out.println("Der er ingen medlemmer i restance");
            return;
        }
        System.out.println("Medlemmer i restance: ");
        for (Member member : members) {
            int dueAmount = controller.getMembershipFee(member);
            System.out.println(member.getiD() + " | " + member.getName() + " | " + dueAmount + " kr.");
        }
    }

    // NYT: Indsamler oplysninger og opretter medlem
    private void createMember() {
        while (true) {
            System.out.println("Opret nyt medlem");

            String name = readText("Indtast medlemmets navn:", Member::validateName);
            LocalDate birthDate = readBirthDate();
            String address = readText("Indtast adresse:", Member::validateAddress);
            String email = readText("Indtast email:", Member::validateEmail);
            int phone = readInt("Indtast telefonnummer:", Member::validatePhone);

            boolean isActive = readMembershipType();
            ActivityType activityType = null;
            List<Discipline> disciplines = List.of();

            if(isActive) {
                activityType = readActivityType();
                disciplines = readDisciplines(scanner, System.out);
            }

            // Member beregner kontigent  i getPriceForMembership()
            int priceForMembership = 0;

            try {
                Member member = controller.createMemberWithDisciplines(name, birthDate, address, email, phone, isActive, disciplines, priceForMembership, activityType);
                System.out.println("Medlemmet " + member.getName() + " er oprettet med medlemsnummer " + member.getiD() + ".");
                //Afslutter metoden og vender tilbage til menuen
                return;

            } catch (IllegalArgumentException e) {
                // Viser fejlbeskeden fra Member
                System.out.println("Medlemmet blev ikke oprettet: " + e.getMessage());
                System.out.println("Indtast oplysningerne igen.");
            }
            catch (IOException e) {
                System.out.println("Medlemmet er oprettet i programmet men kunne ikke gemmes i filen.");
                return;
            }
        }
    }

    // Gentager kun det aktuelle felt, indtil Members validering accepterer det.
    private String readText(String message, Consumer<String> validator) {
        while (true) {
            System.out.println(message);
            String input = scanner.nextLine();
            try {
                validator.accept(input);
                return input;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // NYT: Omdanner brugerens input til et heltal
    private int readInt(String message, IntConsumer validator) {
        while (true) {
            System.out.println(message);

            try {
                int input = Integer.parseInt(scanner.nextLine().strip());
                validator.accept(input);
                return input;
            } catch (NumberFormatException e) {
                System.out.println("Indtast et gyldigt heltal.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // NYT: Omdanner brugerens input til en dato
    private LocalDate readBirthDate() {
        while (true) {
            System.out.println("Indast fødselsdato (åååå-mm-dd): ");
            try {
                LocalDate birthDate = LocalDate.parse(scanner.nextLine().strip());
                Member.validateBirthDate(birthDate);
                return birthDate;
            } catch (DateTimeParseException e) {
                System.out.println("Ugyldig dato. Skriv eksempelvis 2003-03-03");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // NYT Vælger aktivt eller passivt medlemskab
    private boolean readMembershipType() {
        while (true) {
            System.out.println("Vælg medlemskabstype: ");
            System.out.println("1. Aktiv");
            System.out.println("2. Passiv");

            switch (scanner.nextLine().strip()) {
                case "1":
                    return true;
                case "2":
                    return false;
                default:
                    System.out.println("Du skal vælge 1 eller 2");
            }
        }
    }

    // NYT: Vælger motionist eller konkurrencesvømmer
    private ActivityType readActivityType() {
        while (true) {
            System.out.println("Vælg aktivitetstype:");
            System.out.println("1. Motionist");
            System.out.println("2. Konkurrencesvømmer");

            switch (scanner.nextLine().strip()) {
                case "1":
                    return ActivityType.RECREATIONAL;
                case "2":
                    return ActivityType.COMPETITIVE;
                default:
                    System.out.println("Du skal vælge 1 eller 2.");

            }
        }
    }

    // Første valg er primær disciplin for de eksisterende resultater.
    static List<Discipline> readDisciplines(Scanner scanner, PrintStream out) {
        Set<Discipline> disciplines = new LinkedHashSet<>();
        out.println("Vælg en eller flere discipliner. Første valg er primær disciplin.");
        out.println("Tider og top 5 gælder kun den primære disciplin.");
        while (true) {
            out.println("1. Butterfly");
            out.println("2. Crawl");
            out.println("3. Rygcrawl");
            out.println("4. Brystsvømning");
            out.println("0. Færdig");
            out.println("Valgte discipliner: " + disciplines);

            String choice = scanner.nextLine().strip();
            if (choice.equals("0")) {
                if (!disciplines.isEmpty()) {
                    return List.copyOf(disciplines);
                }
                out.println("Du skal vælge mindst én disciplin.");
                continue;
            }
            Discipline discipline = switch (choice) {
                case "1" -> Discipline.BUTTERFLY;
                case "2" -> Discipline.CRAWL;
                case "3" -> Discipline.BACKSTROKE;
                case "4" -> Discipline.BREASTSTROKE;
                default -> null;
            };
            if (discipline == null) {
                out.println("Du skal vælge et tal fra 0 til 4.");
            } else if (!disciplines.add(discipline)) {
                out.println("Den disciplin er allerede valgt.");
            }
        }
    }

    //Opstilling til holdene:
    private void printTeam(String title, List<AthleteMember> team) {
        System.out.println("\n=== " + title + " ===");
        if (team.isEmpty()) {
            System.out.println("Ingen konkurrencesvømmere på holdet.");
            return;
        }
        for (AthleteMember swimmer : team) {
            System.out.println("iD: " + swimmer.getiD()
                    + " | Navn: " + swimmer.getName()
                    + " | Alder: " + swimmer.getAge() + " år"
                    + " | Discipliner: " + swimmer.getDisciplines()
                    + " | Primær disciplin: " + swimmer.getDiscipline());
        }
    }

    //Vis junior- og seniorholdet:
    private void showTeams() {
        try {
            controller.sortAthletes();
        } catch (FileNotFoundException e) {
            System.out.println("Medlemmer kunne ikke indlæses.");
            return;
        }

        printTeam("Juniorholdet (under 18 år)", controller.getJuniorTeam());
        printTeam("Seniorholdet (18 år og derover)", controller.getSeniorTeam());
    }

    //Viser en konkurrencesvømmers resultater:
    private void showAthleteResults() {
        try {
            controller.sortAthletes();
        } catch (FileNotFoundException e) {
            System.out.println("Medlemmer kunne ikke indlæses.");
            return;
        }

        System.out.println("Indtast svømmers iD: ");
        int iD;

        try {
            iD = Integer.parseInt(scanner.nextLine().strip());
        } catch (NumberFormatException e) {
            System.out.println("iD skal være et tal.");
            return;
        }

        AthleteMember athlete = controller.findAthleteByID(iD);
        if (athlete == null) {
            System.out.println("Ingen konkurrencesvømmer med iD " + iD + " fundet.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String trainingDateText = (athlete.getTrainingDate() != null) ? athlete.getTrainingDate().format(formatter) : "Ingen dato";

        System.out.println("\n=== Resultater for " + athlete.getName() + " (iD: " + athlete.getiD() + ") ===");
        System.out.println("Hold: " + (athlete.getAge() >= 18 ? "Seniorholdet" : "Juniorholdet"));
        System.out.println("Discipliner: " + athlete.getDisciplines());
        System.out.println("Resultater for primær disciplin: " + athlete.getDiscipline());
        System.out.println("Bedste træningstid: " + formatTime(athlete.getTrainingResult()) + " (Dato: " + trainingDateText + ")");
        System.out.println("Bedste stævnetid: " + formatTime(athlete.getCompetitionResult()));

        List<Competition> competitions = athlete.getCompetitions();
        if (competitions.isEmpty()) {
            System.out.println("Ingen stævner registreret endnu.");
        } else {
            System.out.println("\n--- Stævneresultater ---");
            for (Competition comp : competitions) {
                System.out.println("Stævne: " + comp.getName()
                        + " | Dato: " + comp.getDate().format(formatter)
                        + " | Disciplin: " + comp.getDiscipline()
                        + " | Placering: " + comp.getPlacement()
                        + " | Tid: " + formatTime(comp.getTime()));
            }
        }
    }

    private void printTop5Team(String teamTitle, List<AthleteMember> swimmers) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        System.out.println("\n=== Top 5 over: " + teamTitle + " ===");

        if (swimmers == null || swimmers.isEmpty()) {
            System.out.println("Der er ingen træningstid registreret for svømmerne i denne disciplin.");
            return;
        }

        for (int i = 0; i < swimmers.size(); i++) {
            AthleteMember s = swimmers.get(i);
            String dateText = (s.getTrainingDate() != null) ? s.getTrainingDate().format(formatter) : "Ukendt dato";
            System.out.println(" " + (i + 1) + ". " + s.getName()
                    + " (iD: " + s.getiD() + ")"
                    + " - Tid: " + formatTime(s.getTrainingResult())
                    + " - Dato: " + dateText);
        }
    }

    private void registerSwimResult() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        try {
            controller.sortAthletes();
        } catch (FileNotFoundException e) {
            System.out.println("Medlemmer kunne ikke indlæses.");
            return;
        }

        System.out.println("Indtast svømmers iD: ");
        int iD;
        try {
            iD = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("iD skal være et tal.");
            return;
        }

        AthleteMember athleteMember = controller.findAthleteByID(iD);
        if (athleteMember == null) {
            System.out.println("Ingen iD match for " + iD + " fundet.");
            return;
        }

        System.out.println("Du har valgt: " + athleteMember.getName() + ". Discipliner: " + athleteMember.getDisciplines());
        System.out.println("Resultater kan registreres for primær disciplin: " + athleteMember.getDiscipline());
        System.out.println("Vælg en disciplin: | BUTTERFLY | CRAWL | BACKSTROKE | BREASTSTROKE |.");
        Discipline chosenDiscipline;
        try {
            chosenDiscipline = Discipline.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Det er ikke en gyldig disciplin.");
            return;
        }

        if (!athleteMember.isActiveInDiscipline(chosenDiscipline)) {
            System.out.println("Afvist! Resultater kan kun registreres for den primære disciplin.");
            return;
        }

        System.out.println("Er det træningstiden eller stævnetiden, der skal ændres?");
        String type = scanner.nextLine();

        try {
            if (type.equalsIgnoreCase("Træningstiden")) {
                System.out.println("Indtast tid i hundredendedele sekund (fx 6532 for 01:05.32): ");
                int newTime = Integer.parseInt(scanner.nextLine().trim());

                System.out.println("Indtast dato (dd-MM-yyyy): ");
                LocalDate date = LocalDate.parse(scanner.nextLine().trim(), formatter);

                boolean isBetter = controller.registerTrainingResult(athleteMember, newTime, date);

                if (isBetter) {
                    System.out.println("Ny træningstid er registreret: " + formatTime(athleteMember.getTrainingResult()) + " (" + date.format(formatter) + ").");
                } else {
                    String oldDate = (athleteMember.getTrainingDate() != null) ? athleteMember.getTrainingDate().format(formatter) : "Ukendt dato";
                    System.out.println("Tiden er ikke bedre end svømmerens nuværende bedste tid (" + formatTime(athleteMember.getTrainingResult()) + " fra " + oldDate + "). Den gamle tid beholdes.");
                }

            } else if (type.equalsIgnoreCase("Stævnetiden")) {
                System.out.println("Indtast navn på stævne: ");
                String competitionName = scanner.nextLine().trim();

                System.out.println("Indtast dato (dd-MM-yyyy): ");
                LocalDate date = LocalDate.parse(scanner.nextLine().trim(), formatter);

                System.out.println("Indtast placering: ");
                int placement = Integer.parseInt(scanner.nextLine().trim());

                System.out.println("Indtast tid i hundredendedele sekund (fx 6532 for 01:05.32): ");
                int newTime = Integer.parseInt(scanner.nextLine().trim());

                int previousBest = athleteMember.getCompetitionResult();
                boolean registered = controller.registerCompetition(athleteMember, competitionName, date, chosenDiscipline, placement, newTime);

                if (registered) {
                    System.out.println("Stævneresultat er registreret for " + athleteMember.getName() + ".");
                    if (previousBest <= 0 || newTime < previousBest) {
                        System.out.println("Ny bedste stævnetid: " + formatTime(newTime));
                    }
                } else {
                    System.out.println("Stævneresultatet kunne ikke registreres. Tjek at navn, placering og tid er gyldige.");
                }
            } else {
                System.out.println("Ugyldigt valg! Indtast (træningstiden) eller (stævnetiden).");
            }
        } catch (NumberFormatException e) {
            System.out.println("Tiden og placeringen skal være et helt tal.");
        } catch (DateTimeParseException e) {
            System.out.println("Ugyldig dato! Brug formatet dd-MM-yyyy (fx 27-11-2026).");
        } catch (IOException e) {
            System.out.println("Resultatet er ændret i programmet, men kunne ikke gemmes i filen");
        }
    }

    private void showTop5() {
        try {
            controller.sortAthletes();
        } catch (FileNotFoundException e) {
            System.out.println("Medlemmer kunne desværre ikke indlæses.");
            return;
        }

        System.out.println("Vælg en disciplin: | BUTTERFLY | CRAWL | BACKSTROKE | BREASTSTROKE |.");
        Discipline chosenDiscipline;
        try {
            chosenDiscipline = Discipline.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Det er ikke en gyldig disciplin.");
            return;
        }


        printTop5Team("Juniorholdet", controller.getTop5JuniorForDiscipline(chosenDiscipline));
        printTop5Team("Seniorholdet", controller.getTop5SeniorForDiscipline(chosenDiscipline));
    }

    private String formatTime(int timeInHundredths) {
        if (timeInHundredths <= 0) return "Ingen tid registreret";
        int minutes = timeInHundredths / 6000;
        int seconds = (timeInHundredths % 6000) / 100;
        int hundredths = timeInHundredths % 100;
        return String.format("%02d:%02d.%02d", minutes, seconds, hundredths);
    }

    private void welcomeMessage() {
        //Farver og figur til pynt:
        String LIGHTBLUE = "\u001B[38;5;39m";
        String DARKBLUE = "\u001B[38;5;21m";
        String RESET = "\u001B[0m";
        String dolphin = "\uD83D\uDC2C";

        //Printer pæn overskrift:
        String[] HeadLine = {
                "██████╗ ███████╗██╗     ███████╗██╗███╗   ██╗███████╗███╗   ██╗",
                "██╔══██╗██╔════╝██║     ██╔════╝██║████╗  ██║██╔════╝████╗  ██║",
                "██║  ██║█████╗  ██║     █████╗  ██║██╔██╗ ██║█████╗  ██╔██╗ ██║",
                "██║  ██║██╔══╝  ██║     ██╔══╝  ██║██║╚██╗██║██╔══╝  ██║╚██╗██║",
                "██████╔╝███████╗███████╗██║     ██║██║ ╚████║███████╗██║ ╚████║",
                "╚═════╝ ╚══════╝╚══════╝╚═╝     ╚═╝╚═╝  ╚═══╝╚══════╝╚═╝  ╚═══╝"
        };

        for (String line : HeadLine) {
            for (char symbol : line.toCharArray()) {
                if (symbol == '█') {
                    System.out.print(LIGHTBLUE + symbol);
                } else if (symbol != ' ') {
                    System.out.print(DARKBLUE + symbol);
                } else {
                    System.out.print(symbol);
                }
            }
            System.out.println(RESET);
        }

        System.out.println("\n                Velkommen til svømmeklubben" + dolphin + "\n\n");
    }

    private void showMembershipFees() {
        List<Member> members = controller.getMembers();

        if (members.isEmpty()) {
            System.out.println("Der er ingen medlemmer endnu");
            return;
        }
        System.out.println("Medlemmernes årlige kontingent: ");

        for (Member member : members) {
            int fee = controller.getMembershipFee(member);
            String paymentStatus = member.isPaid() ? "Betalt" : "Ikke betalt";
            System.out.println(member.getiD() + " | " + member.getName() + " | " + fee + " kr." + " | " + paymentStatus);
        }
    }

    private void showExpectedAnnualIncome() {
        int total = controller.getExpectedAnnualIncome();
        System.out.println("Den totale forventede indtægt for kontingenter er " + total + " kr.");
    }
    private void showMembers(){
        printMembers(controller.getMembers(), System.out);
    }

    public static void printMembers(List<Member> members, java.io.PrintStream out) {

        if(members.isEmpty()){
            out.println("Der er ingen medlemmer endnu");
            return;
        }
        out.println("\nMedlemsoversigt:");
        out.printf("%-6s %-25s %-6s %-13s %-11s %-22s %-10s %s%n",
                "ID",
                "Navn",
                "Alder",
                "Aldersgruppe",
                "Medlemskab",
                "Aktivitetsform",
                "Telefon",
                "E-mail");

        out.println("-".repeat(130));

        for(Member member : members) {
            int age = member.getAge();
            String ageGroup = age < 18 ? "Junior" : "Senior";
            String membership = member.isActive() ? "Aktiv" : "Passiv";

            String activityForm;
            if (!member.isActive()) {
                activityForm = "-";
            }
            else if (member.getActivityType() == ActivityType.COMPETITIVE) {
                activityForm = "Konkurrencesvømmer";
            }
            else {
                activityForm = "Motionist";
            }
            out.printf("%-6d %-25s %-6d %-13s %-11s %-22s %-10d %s%n",
            member.getiD(),
            member.getName(),
            age,
            ageGroup,
            membership,
            activityForm,
            member.getPhone(),
            member.getEmail());
        }
        out.println("\nAntal medlemmer: " + members.size());
    }
    private void showPaymentOverview() {
        int expectedIncome = controller.getExpectedAnnualIncome();
        int paidIncome = controller.getPaidIncome();
        int outstandingIncome = controller.getUnpaidIncome();

        System.out.println("Kontingentoversigt:");
        System.out.println("Forventet kontingentindtægt: " + expectedIncome + " kr.");
        System.out.println("Indbetalt kontingent: " + paidIncome + " kr.");
        System.out.println("Manglende kontingent: " + outstandingIncome + " kr.");
    }
}
