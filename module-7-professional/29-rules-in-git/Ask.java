import ilog.rules.res.model.*;
import ilog.rules.res.model.archive.IlrArchiveManager;
import ilog.rules.res.session.*;
import ilog.rules.res.session.config.*;
import java.io.FileInputStream;
import java.util.jar.JarInputStream;
import java.util.logging.*;
import loan.*;

/** Asks one RuleApp file about Dora: 95,000 for a car, income 90,000. Start: java ... Ask build/loan_app.jar */
public class Ask {
    public static void main(String[] args) throws Exception {
        Logger.getLogger("com.ibm.rules").setLevel(Level.WARNING);
        IlrSessionFactoryConfig config = IlrJ2SESessionFactory.createDefaultConfig();
        config.getXUConfig().getPersistenceConfig().setPersistenceType(IlrPersistenceType.MEMORY);
        config.getXUConfig().getManagedXOMPersistenceConfig().setPersistenceType(IlrPersistenceType.MEMORY);
        IlrJ2SESessionFactory factory = new IlrJ2SESessionFactory(config);
        IlrRepositoryFactory tools = factory.createManagementSession().getRepositoryFactory();
        IlrMutableRepository repository = tools.createRepository();
        try (JarInputStream file = new JarInputStream(new FileInputStream(args[0]))) {
            for (IlrMutableRuleAppInformation ruleApp : new IlrArchiveManager().read(tools, file)) repository.addRuleApp(ruleApp);
        }
        Loan loan = new Loan(95000, "Car", new Borrower("Dora", 90000, "FR"));
        IlrSessionRequest request = factory.createRequest();
        request.setRulesetPath(IlrPath.parsePath("/loan_app/check_loan"));
        request.setInputParameter("theLoan", loan);
        Loan answer = (Loan) factory.createStatelessSession().execute(request).getOutputParameters().get("theLoan");
        System.out.println("Dora: approved " + answer.isApproved() + ", rate " + answer.getRate() + ", " + answer.getReasons());
        factory.release();
    }
}
