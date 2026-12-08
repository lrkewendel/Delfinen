package datasource;

import DelfinenSwimTypes.Discipline;
import position.AthleteMember;
import position.Member;
import position.ActivityType;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class FileHandler {

    private String fileName;
    private static final String LEGACY_HEADER = "iD;name;birthDate;address;email;phone;isActive;discipline;priceForMembership;trainingResult;trainingDate;competitionResult";
    private static final String PAYMENT_HEADER = LEGACY_HEADER + ";paid";
    private static final String HEADER = PAYMENT_HEADER + ";activityType";
    private int skippedLineCount;

    public FileHandler(String fileName) {
        this.fileName = fileName;
    }

    public void saveMembers(List<Member> members)
            throws FileNotFoundException, java.io.UnsupportedEncodingException {
        try (PrintStream out = new PrintStream(new File(fileName), "UTF-8")) {
            out.println(HEADER);

            for (Member member : members) {
                out.println(toCsvLine(member));
            }
        }
    }

    private String toCsvLine(Member member){

        String trainingResult = "";
        String trainingDate = "";
        String competitionResult = "";
        // Primær disciplin står først, så eksisterende tider bevarer deres disciplin.
        String discipline = member.getDisciplines().stream()
                .map(Discipline::name).collect(Collectors.joining(","));
        String activityType = member.getActivityType() == null ? "" : member.getActivityType().name();

        if(member instanceof AthleteMember athleteMember) {
            trainingResult = String.valueOf(athleteMember.getTrainingResult());
            trainingDate = (athleteMember.getTrainingDate() !=null) ? athleteMember.getTrainingDate().toString() : "";
            competitionResult = String.valueOf(athleteMember.getCompetitionResult());
        }

        return member.getiD() + ";"
                +member.getName() + ";"
                +member.birthDate() + ";"
                +member.getAddress() + ";"
                +member.getEmail() + ";"
                +member.getPhone() + ";"
                +member.isActive() + ";"
                +discipline + ";"
                +member.getPriceForMembership() + ";"
                +trainingResult + ";"
                +trainingDate + ";"
                +competitionResult + ";"
                +member.isPaid() + ";"
                +activityType;
    }

    public int getSkippedLineCount() {
        return skippedLineCount;
    }

    public List<Member>loadMembers()
        throws FileNotFoundException{

        List<Member> members = new ArrayList<>();
        Set<Integer> memberIds = new HashSet<>();
        skippedLineCount = 0;

        Scanner fileScanner = new Scanner(new File(fileName), "UTF-8");
        boolean firstLine = true;

        while (fileScanner.hasNextLine()){
            String line = fileScanner.nextLine();

            if(firstLine && (line.equals(HEADER) || line.equals(PAYMENT_HEADER) || line.equals(LEGACY_HEADER))){
                firstLine = false;
                continue;
            }

            firstLine = false;
            Member member = parseMember(line);

            if(member == null) {
                skippedLineCount++;
            } else if (!memberIds.add(member.getiD())) {
                skippedLineCount++;
            } else {
                members.add(member);
            }
        }
        fileScanner.close();
        return members;
    }

    private Member parseMember(String line) {
        String[] fields = line.split(";", -1);

        if (fields.length < 12 || fields.length > 14) {
            return null;
        }

        try {
            int iD = Integer.parseInt(fields[0]);
            String name = fields[1];
            LocalDate birthDate = LocalDate.parse(fields[2]);
            String address = fields[3];
            String email = fields[4];
            int phone = Integer.parseInt(fields[5]);
            if (!fields[6].equalsIgnoreCase("true") && !fields[6].equalsIgnoreCase("false")) {
                return null;
            }
            boolean isActive = Boolean.parseBoolean(fields[6]);
            List<Discipline> disciplines = new ArrayList<>();
            if (!fields[7].isEmpty()) {
                for (String value : fields[7].split(",", -1)) {
                    disciplines.add(Discipline.valueOf(value.strip()));
                }
            }
            Discipline discipline = disciplines.isEmpty() ? null : disciplines.get(0);
            int priceForMembership = Integer.parseInt(fields[8]);

            boolean paid = false;

            if (fields.length >= 13) {
                if (!fields[12].equalsIgnoreCase("true") && !fields[12].equalsIgnoreCase("false")) {
                    return null;
                }
                paid = Boolean.parseBoolean(fields[12]);
            }
            ActivityType activityType;
            if (fields.length == 14) {
                activityType = fields[13].isEmpty() ? null : ActivityType.valueOf(fields[13]);
            }
            else {
                boolean hasResultData = !fields[9].isEmpty() || !fields[10].isEmpty() || !fields[11].isEmpty();
                if (!isActive && hasResultData) {
                    return null;
                }
                if (!isActive) {
                    activityType = null;
                } else {
                    activityType = hasResultData ? ActivityType.COMPETITIVE : ActivityType.RECREATIONAL;
                }
            }
            Member member;
            if (activityType == ActivityType.COMPETITIVE) {
                int trainingResult = fields[9].isEmpty() ? 0 : Integer.parseInt(fields[9]);

                LocalDate trainingDate = fields[10].isEmpty() ? null : LocalDate.parse(fields[10]);

                int competitionResult = fields[11].isEmpty() ? 0 : Integer.parseInt(fields[11]);

                member = new AthleteMember(iD, name, birthDate, address, email, phone, isActive, discipline, priceForMembership, trainingResult, trainingDate, competitionResult);
            } else {
                member = new Member (iD, name, birthDate, address, email, phone, isActive, discipline, priceForMembership, activityType);
            }
            if (isActive) {
                for (Discipline selected : disciplines) {
                    member.addDiscipline(selected);
                }
            }
            if (paid) {
                member.registerPayment();
            }
            return member;

        } catch (IllegalArgumentException | DateTimeParseException e) {
            return null;
        }
    }
}
