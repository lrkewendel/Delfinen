package position;

import DelfinenSwimTypes.Discipline;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Chairman {
    private List<Member> listOfMembers = new ArrayList<>();
    private int count = 1;

    public void loadMembers(List<Member> members) {
        listOfMembers.clear();
        listOfMembers.addAll(members);
        count = 1;
        for (Member member : members) {
            if (member.getiD() >= count) {
                count = member.getiD() + 1;
            }
        }
    }

    public Member creatMember(String name, LocalDate birthDate,
                              String address, String email, int phone,
                              boolean isActive, Discipline discipline,
                              int priceForMembership, ActivityType activityType) {
        Member member;
        if (activityType == ActivityType.COMPETITIVE) {
            member = new AthleteMember(count, name, birthDate, address, email, phone, isActive, discipline, priceForMembership, 0, null, 0);
        } else {
            member = new Member(count, name, birthDate, address, email, phone, isActive, discipline, priceForMembership, activityType);
        }
        listOfMembers.add(member);
        count++;
        return member;
    }

    public List<Member> getListOfMembers() {
        return listOfMembers;
    }
}


