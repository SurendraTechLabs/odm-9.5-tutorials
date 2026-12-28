import ilog.rules.res.model.*;
import ilog.rules.res.model.archive.IlrArchiveManager;
import ilog.rules.res.session.IlrJ2SESessionFactory;
import ilog.rules.res.session.config.*;
import java.io.FileInputStream;
import java.util.jar.JarInputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Opens the RuleApp file and gives you a factory. You need this only once in a program. */
public class Rules {
    public static final String RULEAPP = "ruleApp_loan_app_1.0.jar";
    public static final String PATH = "/loan_app/check_loan";

    private static final Logger LOG = Logger.getLogger("com.ibm.rules");

    public static IlrJ2SESessionFactory open() throws Exception {
        LOG.setLevel(Level.WARNING);   // show only warnings and errors of the engine

        // The rules and the Java model live in the memory of this program, not on a server.
        IlrSessionFactoryConfig config = IlrJ2SESessionFactory.createDefaultConfig();
        config.getXUConfig().getPersistenceConfig().setPersistenceType(IlrPersistenceType.MEMORY);
        config.getXUConfig().getManagedXOMPersistenceConfig().setPersistenceType(IlrPersistenceType.MEMORY);
        IlrJ2SESessionFactory factory = new IlrJ2SESessionFactory(config);

        // Put the RuleApp from the file into this memory.
        IlrRepositoryFactory tools = factory.createManagementSession().getRepositoryFactory();
        IlrMutableRepository repository = tools.createRepository();
        try (JarInputStream file = new JarInputStream(new FileInputStream(RULEAPP))) {
            for (IlrMutableRuleAppInformation ruleApp : new IlrArchiveManager().read(tools, file)) {
                if (repository.getRuleApp(ruleApp.getName(), ruleApp.getVersion()) == null) {
                    repository.addRuleApp(ruleApp);
                }
            }
        }
        return factory;
    }
}
