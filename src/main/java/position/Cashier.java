package position;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
public class Cashier {

    public void managePayment(Member member){
        member.registerPayment();
    }
    //Arrears = restance
    public List<Member> getMembersInArrears(List<Member> members) {
        List<Member> membersInArrears = new ArrayList<>();

        for (Member member : members) {
            if (!member.isPaid()) {
                membersInArrears.add(member);
            }
        }
        return membersInArrears;
    }

    public int calculateExpectedAnnualIncome(List<Member> members, LocalDate date){
        int total = 0;
        for (Member member : members) {
            total += member.calculateFee(date);
        }
        return total;
    }

    public int calculateMembershipFee(Member member, LocalDate date) {
        return member.calculateFee(date);
    }

    public int calculatePaidIncome(List<Member> members, LocalDate date) {
        int total = 0;

        for (Member member : members) {
            if (member.isPaid()) {
                total += member.calculateFee(date);
            }
        }
        return total;
    }

    public int calculateUnpaidIncome(List<Member> members, LocalDate date) {
        int total = 0;

        for (Member member : members) {
            if (!member.isPaid()) {
                total += member.calculateFee(date);
            }
        }
        return total;
    }
}
