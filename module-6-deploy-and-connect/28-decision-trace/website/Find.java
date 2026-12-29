import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Finds the receipt of one decision. Start: java Find.java L-1228-143000-123 */
public class Find {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) { System.out.println("Please give me the number of the decision."); return; }
        for (String line : Files.readAllLines(Path.of("decisions.jsonl"))) {
            if (!line.contains("\"number\":\"" + args[0] + "\"")) continue;
            System.out.println("Time      " + find(line, "\"time\":\"([^\"]+)\""));
            System.out.println("Rules     " + find(line, "\"rules\":\"([^\"]+)\""));
            System.out.println("Question  " + find(line, "\"question\":(.*),\"way\":"));
            System.out.println("Way");
            for (String step : find(line, "\"way\":\\[(.*?)\\],\"result\"").split(",(?=\")")) {
                String s = step.replace("\"", "");
                boolean isStep = s.contains(">") || s.equals("loan flow");
                System.out.println((isStep ? "  " : "      fired: ") + s);
            }
            System.out.println("Result    approved: " + find(line, "\"result\":.*?\"approved\":(true|false)"));
            System.out.println("Reasons   " + find(line, "\"reasons\":\\[(.*?)\\]"));
            return;
        }
        System.out.println("There is no decision with the number " + args[0]);
    }

    static String find(String line, String pattern) {
        Matcher m = Pattern.compile(pattern).matcher(line);
        return m.find() ? m.group(1) : "";
    }
}
