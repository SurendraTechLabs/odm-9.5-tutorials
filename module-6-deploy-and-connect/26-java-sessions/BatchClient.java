import ilog.rules.res.model.IlrPath;
import ilog.rules.res.session.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.*;
import loan.*;

/** Reads test-cases.txt and counts. Start it with the word "loop" to open a new factory for every loan. */
public class BatchClient {

    public static void main(String[] args) throws Exception {
        boolean loop = args.length > 0 && args[0].equals("loop");
        PrintStream screen = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));   // hide the text of the rules
        int approved = 0;
        int rejected = 0;

        long start = System.nanoTime();
        IlrJ2SESessionFactory factory = Rules.open();
        for (String line : Files.readAllLines(Path.of("test-cases.txt"))) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            if (loop) {
                factory.release();
                factory = Rules.open();
            }
            IlrSessionRequest request = factory.createRequest();
            request.setRulesetPath(IlrPath.parsePath(Rules.PATH));
            request.setInputParameter("theLoan", read(line));
            IlrSessionResponse response = factory.createStatelessSession().execute(request);
            Loan answer = (Loan) response.getOutputParameters().get("theLoan");
            if (answer.isApproved()) {
                approved++;
            } else {
                rejected++;
            }
        }
        factory.release();
        screen.println("approved " + approved + ", rejected " + rejected
            + ", time " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }

    /** name | type | amount | income | country | debts: 40000u is unpaid, 60000p is paid */
    static Loan read(String line) {
        String[] field = line.split("\\|");
        Borrower borrower = new Borrower(field[0].trim(), Integer.parseInt(field[3].trim()), field[4].trim());
        for (String debt : field[5].trim().split(",")) {
            debt = debt.trim();
            if (!debt.isEmpty()) {
                borrower.debt(Integer.parseInt(debt.replaceAll("\\D", "")), debt.contains("p"));
            }
        }
        return new Loan(Integer.parseInt(field[2].trim()), field[1].trim(), borrower);
    }
}
