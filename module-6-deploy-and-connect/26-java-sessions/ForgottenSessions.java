import ilog.rules.res.model.IlrPath;
import ilog.rules.res.session.*;

/** Opens stateful sessions and never closes them. Do not do this. */
public class ForgottenSessions {

    public static void main(String[] args) throws Exception {
        IlrJ2SESessionFactory factory = Rules.open();
        int open = 0;
        try {
            while (open < 1000) {
                factory.createStatefulSession(IlrPath.parsePath(Rules.PATH), null, null, false);
                open++;
            }
        } catch (IlrSessionException problem) {
            System.out.println("Open sessions: " + open);
            Throwable reason = problem;
            while (reason.getCause() != null) {
                reason = reason.getCause();
            }
            System.out.println("Then: " + reason.getMessage());
        }
        factory.release();
    }
}
