import ilog.rules.res.model.IlrPath;
import ilog.rules.res.session.*;
import loan.*;

public class StatelessClient {

    public static void main(String[] args) throws Exception {
        // 1. The factory: expensive, so only once
        IlrJ2SESessionFactory factory = Rules.open();

        // 2. The session
        IlrStatelessSession session = factory.createStatelessSession();

        Loan bruno = new Loan(60000, "Car", new Borrower("Bruno", 90000, "FR"));
        Loan carla = new Loan(80001, "Car", new Borrower("Carla", 15000, "FR"));

        for (Loan loan : new Loan[] {bruno, carla}) {
            // 3. The request
            IlrSessionRequest request = factory.createRequest();
            request.setRulesetPath(IlrPath.parsePath(Rules.PATH));
            request.setInputParameter("theLoan", loan);

            // 4. Ask
            IlrSessionResponse response = session.execute(request);

            // 5. The answer
            Loan answer = (Loan) response.getOutputParameters().get("theLoan");
            System.out.println(answer.getBorrower().getName() + ": approved " + answer.isApproved()
                + ", rate " + answer.getRate() + ", fee " + answer.getFee() + ", " + answer.getReasons());
        }
        factory.release();
    }
}
