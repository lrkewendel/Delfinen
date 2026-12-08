package domainmodel;
import Competitions.Competition;
import DelfinenSwimTypes.Discipline;
import position.ActivityType;
import position.Cashier;
import position.Chairman;
import position.Member;
import java.time.LocalDate;
import DelfinenSwimTypes.SwimTeam;
import datasource.FileHandler;
import position.*;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;
import java.io.IOException;


public class Controller {
    private final FileHandler fileHandler = new FileHandler("members.csv");
    private final SwimTeam swimTeam = new SwimTeam();
    private final Trainer trainer = new Trainer(swimTeam);
    private final Cashier cashier = new Cashier();
    private final Chairman chairman = new Chairman();
    private final List<Member> loadedMembers = chairman.getListOfMembers();

    public List<Member> getMembers() {
        return loadedMembers;
    }

    public int getMembershipFee(Member member) {
        return cashier.calculateMembershipFee(member, LocalDate.now());
    }
    public Member createMember(String name, LocalDate birthDate, String address, String email, int phone, boolean isActive, Discipline discipline, int priceForMembership, ActivityType activityType) throws IOException {
        Member member = chairman.creatMember(name, birthDate, address, email, phone, isActive, discipline, priceForMembership, activityType);
        saveMembers();
        return member;
    }

    public boolean registerPayment (int memberId) throws IOException {
        for (Member member : loadedMembers) {
            if (member.getiD() == memberId) {
                cashier.managePayment(member);
                saveMembers();
                return true;
            }
        }
        return false;
    }

    public Member createMemberWithDisciplines(String name, LocalDate birthDate,
            String address, String email, int phone, boolean isActive,
            List<Discipline> disciplines, int priceForMembership,
            ActivityType activityType)

            throws IOException {
        if (disciplines == null || disciplines.stream().anyMatch(d -> d == null)
                || (isActive && disciplines.isEmpty())
                || (!isActive && !disciplines.isEmpty())) {
            throw new IllegalArgumentException("Aktive medlemmer skal vælge mindst én disciplin; passive ingen.");
        }

        Discipline primary = disciplines.isEmpty() ? null : disciplines.get(0);
        Member member = chairman.creatMember(name, birthDate, address, email,
                phone, isActive, primary, priceForMembership, activityType);
        for (Discipline discipline : disciplines) {
            member.addDiscipline(discipline);
        }
        saveMembers();
        return member;
    }

    public int getExpectedAnnualIncome() {
        return cashier.calculateExpectedAnnualIncome(getMembers(), LocalDate.now());
    }
    public int getPaidIncome() {
        return cashier.calculatePaidIncome(getMembers(), LocalDate.now());
    }

    public int getUnpaidIncome() {
        return cashier.calculateUnpaidIncome(getMembers(), LocalDate.now());
    }

    public List<Member> getMembersInArrears() {
        return cashier.getMembersInArrears(getMembers());
    }

    public void sortAthletes() throws FileNotFoundException {
        swimTeam.sortMembers(loadedMembers);
    }

    public Map<Discipline, List<AthleteMember>> getTop5Senior() {return trainer.getTop5Senior();}

    public Map<Discipline, List<AthleteMember>> getTop5Junior() {return trainer.getTop5Junior();}

    public List<AthleteMember> getSeniorTeam(){
        return swimTeam.getSeniorTeam();
    }

    public List<AthleteMember> getJuniorTeam(){return swimTeam.getJuniorTeam();}

    public List<AthleteMember> getTop5SeniorForDiscipline(Discipline discipline) {
        return trainer.getTop5SeniorForDiscipline(discipline);
    }

    public List<AthleteMember> getTop5JuniorForDiscipline(Discipline discipline) {
        return trainer.getTop5JuniorForDiscipline(discipline);
    }

    public boolean registerTrainingResult(AthleteMember athlete, int newTime, LocalDate date) throws IOException {
        boolean isBetter = trainer.registerTrainingResult(athlete, newTime, date);
        if (isBetter) {
            saveLoadedMembers();
        }
        return isBetter;
    }

    public boolean registerCompetition(AthleteMember athlete, String competitionName, LocalDate date, Discipline discipline, int placement, int newTime) throws IOException {
        if (athlete == null) {
            return false;
        }

        boolean registered = trainer.registerCompetition(athlete, competitionName, date, discipline, placement, newTime);
        if (registered) {
            saveLoadedMembers();
        }
        return registered;
    }

    public List<Competition> getCompetitionsForAthlete(int athleteId) {
        AthleteMember athlete = findAthleteByID(athleteId);
        if (athlete == null) {
            return List.of();
        }
        return athlete.getCompetitions();
    }

    public void loadMembers() throws IOException {
        FileHandler source = fileHandler;
        List<Member> members;

        try {
            members = source.loadMembers();
        } catch (FileNotFoundException e) {
            source = new FileHandler("members-example.csv");
            members = source.loadMembers();
        }

        if (source.getSkippedLineCount() > 0) {
            throw new IOException("Medlemsfilen indeholder " + source.getSkippedLineCount() + " ugyldige linjer. Ret filen og genstart programmet");
        }
        chairman.loadMembers(members);
    }

    public void saveMembers () throws IOException {
        fileHandler.saveMembers(loadedMembers);
    }

    private void saveLoadedMembers() throws IOException {
        saveMembers();
    }

    public AthleteMember findAthleteByID(int iD) {
        for (AthleteMember athlete : trainer.getSeniorTeam()) {
            if (athlete.getiD() == iD) return athlete;
        }
        for (AthleteMember athlete : trainer.getJuniorTeam()) {
            if (athlete.getiD() == iD) return athlete;
        }
        return null;
    }
}
