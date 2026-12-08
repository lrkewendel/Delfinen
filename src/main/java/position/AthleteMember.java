package position;

import Competitions.Competition;
import DelfinenSwimTypes.Discipline;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AthleteMember extends Member{

    private int trainingResult;
    private LocalDate trainingDate;
    private int competitionResult;
    private List<Competition> competitions = new ArrayList<>();

    public AthleteMember(int iD, String name, LocalDate birthDate, String address, String email, int phone, boolean isActive, Discipline discipline, int priceForMembership, int trainingResult, LocalDate trainingDate, int competitionResult){
        super(iD, name, birthDate, address, email, phone, isActive, discipline, priceForMembership, ActivityType.COMPETITIVE);
        this.trainingResult = trainingResult;
        this.trainingDate = trainingDate;
        this.competitionResult = competitionResult;
    }

    public boolean isActiveInDiscipline(Discipline discipline){return getDiscipline() == discipline;}

    public int getTrainingResult(){
        return trainingResult;
    }

    public LocalDate getTrainingDate(){ return trainingDate;}

    public int getCompetitionResult() {
        return competitionResult;
    }

    public void setTrainingResult(int trainingResult) {
        this.trainingResult = trainingResult;
    }

    public void setTrainingDate(LocalDate trainingDate) {this.trainingDate = trainingDate;}

    public void setCompetitionResult(int competitionResult) {
        this.competitionResult = competitionResult;
    }

    public int getResults(){
        if (trainingResult <= 0) return competitionResult;
        if (competitionResult <= 0) return trainingResult;
        return Math.min(trainingResult, competitionResult);
    }

    public void addCompetition(Competition competition) {
        if (competition != null) {
            competitions.add(competition);
        }
    }

    public List<Competition> getCompetitions() {
        return competitions;
    }
}
