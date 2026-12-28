import ilog.rules.res.model.IlrPath;
import ilog.rules.res.session.*;
import java.io.OutputStream;
import java.io.PrintStream;
import loan.*;

public class SpeedTest {
    static final PrintStream SCREEN = System.out;

    static void ask(IlrJ2SESessionFactory factory) throws Exception {
        IlrSessionRequest request = factory.createRequest();
        request.setRulesetPath(IlrPath.parsePath(Rules.PATH));
        request.setInputParameter("theLoan", new Loan(60000, "Car", new Borrower("Bruno", 90000, "FR")));
        factory.createStatelessSession().execute(request);
    }

    static double milliseconds(long start) {
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    public static void main(String[] args) throws Exception {
        // Our rules print text. Thousands of lines on the screen would change the result.
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));

        long start = System.nanoTime();
        IlrJ2SESessionFactory factory = Rules.open();
        SCREEN.printf("Open the factory:   %8.1f ms%n", milliseconds(start));

        start = System.nanoTime();
        ask(factory);
        SCREEN.printf("First decision:     %8.1f ms%n", milliseconds(start));

        for (int i = 0; i < 20000; i++) {   // warm up, not counted
            ask(factory);
        }
        int count = 100000;
        start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            ask(factory);
        }
        double total = milliseconds(start);
        SCREEN.printf("%d decisions:   %8.1f ms, one: %.4f ms%n", count, total, total / count);
        factory.release();
    }
}
