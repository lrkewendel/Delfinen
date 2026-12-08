package position;

import Competitions.Competition;
import DelfinenSwimTypes.Discipline;
import DelfinenSwimTypes.SwimTeam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class Trainer {

    private SwimTeam swimTeam;

    public Trainer(SwimTeam swimTeam){this.swimTeam = swimTeam;}

    public boolean registerTrainingResult(AthleteMember athleteMember, int newTime, LocalDate date) {
        if(athleteMember == null || date == null || date.isAfter(LocalDate.now())){
            return false;
        }
        if (athleteMember.getDiscipline() == null || !athleteMember.isActiveInDiscipline(athleteMember.getDiscipline())) {
            return false;
        }
        if (newTime <= 0) {
            return false;
        }
        if (athleteMember.getTrainingResult() <= 0 || newTime < athleteMember.getTrainingResult()) {
            athleteMember.setTrainingResult(newTime);
            athleteMember.setTrainingDate(date);
            return true;
        }
        return false;
    }

    public boolean registerCompetition(AthleteMember athleteMember, String competitionName, LocalDate date, Discipline discipline, int placement, int newTime) {
        if (athleteMember == null || competitionName == null || competitionName.isBlank() || date == null || discipline == null) {
            return false;
        }
        if (newTime <= 0 || placement <= 0) {
            return false;
        }
        if (!athleteMember.isActiveInDiscipline(discipline)) {
            return false;
        }

        Competition competition = new Competition(competitionName, date, discipline, placement, newTime);
        athleteMember.addCompetition(competition);

        if (athleteMember.getCompetitionResult() <= 0 || newTime < athleteMember.getCompetitionResult()) {
            athleteMember.setCompetitionResult(newTime);
        }

        return true;
    }

    public Map<Discipline, List<AthleteMember>> getTop5Senior(){
        return swimTeam.getTop5Senior();
    }

    public Map<Discipline, List<AthleteMember>> getTop5Junior(){
        return swimTeam.getTop5Junior();
    }

    public List<AthleteMember> getSeniorTeam(){
        return swimTeam.getSeniorTeam();
    }

    public List<AthleteMember> getJuniorTeam(){
        return swimTeam.getJuniorTeam();
    }

    public List<AthleteMember> getTop5SeniorForDiscipline(Discipline discipline) {
        return swimTeam.getTop5ForDiscipline(swimTeam.getSeniorTeam(), discipline);
    }

    public List<AthleteMember> getTop5JuniorForDiscipline(Discipline discipline) {
        return swimTeam.getTop5ForDiscipline(swimTeam.getJuniorTeam(), discipline);
    }
}
