package DelfinenSwimTypes;

import position.AthleteMember;
import position.Member;
import position.Trainer;

import java.util.*;

public class SwimTeam {

    private List<AthleteMember> seniorTeam = new ArrayList<>();
    private List<AthleteMember> juniorTeam = new ArrayList<>();

    public SwimTeam() {}

    public void sortMembers(List<Member> MembersFromFile) {
        seniorTeam.clear();
        juniorTeam.clear();

        if (MembersFromFile == null){
            return;
        }

        for (Member member : MembersFromFile) {
            if (member instanceof AthleteMember athleteMember && athleteMember.isActive()) {
                if (athleteMember.getAge() >= 18) {
                    seniorTeam.add(athleteMember);
                } else {
                    juniorTeam.add(athleteMember);
                }
            }
        }
    }

    public List<AthleteMember> getTop5ForDiscipline(List<AthleteMember> team, Discipline discipline) {
        if(team == null || discipline == null){
            return List.of();
        }

        return team.stream()
                .filter(athleteMember -> athleteMember.getDiscipline() == discipline)
                .filter(athleteMember -> athleteMember.getTrainingResult() > 0)
                .sorted(Comparator.comparingInt(AthleteMember::getTrainingResult))
                .limit(5)
                .toList();
    }

    public Map<Discipline, List<AthleteMember>> getTop5Senior() {
        Map<Discipline, List<AthleteMember>> top5Map = new EnumMap<>(Discipline.class);
        for (Discipline discipline : Discipline.values()) {
            top5Map.put(discipline, getTop5ForDiscipline(seniorTeam, discipline));
        }
        return top5Map;
    }

    public Map<Discipline, List<AthleteMember>> getTop5Junior() {
        Map<Discipline, List<AthleteMember>> top5Map = new EnumMap<>(Discipline.class);
        for (Discipline discipline : Discipline.values()) {
            top5Map.put(discipline, getTop5ForDiscipline(juniorTeam, discipline));
        }
        return top5Map;
    }

    public List<AthleteMember> getSeniorTeam() {
        return seniorTeam;
    }

    public List<AthleteMember> getJuniorTeam() {
        return juniorTeam;
    }

    public List<AthleteMember> getTop5SeniorForDiscipline(Discipline discipline) {
        return getTop5ForDiscipline(seniorTeam, discipline);
    }

    public List<AthleteMember> getTop5JuniorForDiscipline(Discipline discipline) {
        return getTop5ForDiscipline(juniorTeam, discipline);
    }

    public List<AthleteMember> getSeniorTeamByDiscipline(Discipline discipline) {
        return seniorTeam.stream()
                .filter(athlete -> athlete.isActiveInDiscipline(discipline))
                .toList();
    }

    public List<AthleteMember> getJuniorTeamByDiscipline(Discipline discipline) {
        return juniorTeam.stream()
                .filter(athlete -> athlete.isActiveInDiscipline(discipline))
                .toList();
    }

    public AthleteMember findAthleteById(int id) {
        for (AthleteMember athlete : seniorTeam) {
            if (athlete.getiD() == id) {
                return athlete;
            }
        }
        for (AthleteMember athlete : juniorTeam) {
            if (athlete.getiD() == id) {
                return athlete;
            }
        }
        return null;
    }
}
