import ilog.rules.res.model.IlrPath;
import ilog.rules.res.session.*;
import java.util.HashMap;
import java.util.Map;
import loan.*;

/** Start it with the word "reset" to call reset before every loan. */
public class StatefulClient {

    public static void main(String[] args) throws Exception {
        boolean reset = args.length > 0 && args[0].equals("reset");
        IlrJ2SESessionFactory factory = Rules.open();
        IlrStatefulSession session =
            factory.createStatefulSession(IlrPath.parsePath(Rules.PATH), null, null, false);
        session.setTraceEnabled(true);
        session.getTraceFilter().setInfoTotalRulesFired(true);

        Loan bruno = new Loan(60000, "Car", new Borrower("Bruno", 90000, "FR"));
        Loan carla = new Loan(80001, "Car", new Borrower("Carla", 15000, "FR"));

        for (Loan loan : new Loan[] {bruno, carla}) {
            if (reset) {
                session.reset();
            }
            Map<String, Object> question = new HashMap<>();
            question.put("theLoan", loan);
            IlrSessionResponse response = session.execute(question);

            Loan answer = (Loan) response.getOutputParameters().get("theLoan");
            System.out.println(answer.getBorrower().getName() + ": approved " + answer.isApproved()
                + ", rate " + answer.getRate() + ", fee " + answer.getFee() + ", " + answer.getReasons()
                + ", rules fired: " + response.getRulesetExecutionTrace().getTotalRulesFired());
        }
        session.close();
        factory.release();
    }
}
