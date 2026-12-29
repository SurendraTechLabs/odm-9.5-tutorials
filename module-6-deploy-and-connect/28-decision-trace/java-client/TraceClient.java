import ilog.rules.res.model.IlrPath;
import ilog.rules.res.session.*;
import ilog.rules.res.session.ruleset.*;
import java.util.List;
import loan.*;

/** Asks one question in Java, and prints the way of the engine. */
public class TraceClient {
    public static void main(String[] args) throws Exception {
        IlrJ2SESessionFactory factory = Rules.open();

        Borrower carla = new Borrower();
        carla.setName("Carla");
        carla.setAnnualIncome(15000);
        carla.setCountry("FR");
        Loan loan = new Loan();
        loan.setType("Car");
        loan.setAmount(80001);
        loan.setBorrower(carla);

        IlrSessionRequest request = factory.createRequest();
        request.setRulesetPath(IlrPath.parsePath("/loan_app/1.0/check_loan/1.0"));
        request.setInputParameter("theLoan", loan);
        request.setUserData("carla-1");
        request.setTraceEnabled(true);
        request.getTraceFilter().setInfoExecutionEvents(true);

        IlrSessionResponse response = factory.createStatelessSession().execute(request);

        System.out.println("Rules: " + response.getCanonicalRulesetPath());
        System.out.println("Number: " + response.getExecutionId());
        print(response.getRulesetExecutionTrace().getExecutionEvents(), "  ");
        factory.release();
    }

    /** A step can contain rules and other steps. */
    static void print(List<IlrExecutionEvent> events, String space) {
        for (IlrExecutionEvent event : events) {
            if (event instanceof IlrTaskEvent step) {
                System.out.println(space + step.getTaskInformation().getBusinessName());
                print(step.getSubExecutionEvents(), space + "  ");
            } else if (event instanceof IlrRuleEvent rule) {
                System.out.println(space + "fired: " + rule.getRuleInformation().getBusinessName());
            }
        }
    }
}
