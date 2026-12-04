package position;
import java.time.LocalDate;
import java.util.List;
public class Cashier {

    public void managePayment(Member member){
        member.registerPayment();
    }

    public int manageDiscount(){
        throw new UnsupportedOperationException("Ikke implementeret endnu");
    }

    public int membersOverdue(){
        throw new UnsupportedOperationException("Ikke implementeret endnu");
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
}
