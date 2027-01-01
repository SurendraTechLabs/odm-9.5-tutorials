import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.regex.*;

/**
 * The same 2,000 customers on a new server. The answers of ODM 9.5 are in tests/odm-answers.txt.
 * Start: java tests/Compare.java      ODM_SERVER: the address of the new server
 */
public class Compare {
    public static void main(String[] args) throws Exception {
        String server = System.getenv().getOrDefault("ODM_SERVER", "http://localhost:9060");
        HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        int same = 0, other = 0;
        for (String line : Files.readAllLines(Path.of("tests/odm-answers.txt"))) {
            if (line.isBlank()) continue;
            String[] f = line.split("\\|", 3);
            String question = "{\"request\":{\"car\":{\"value\":" + number(f[0], "car") + ",\"electric\":" + f[0].contains("electric") + "},\"driver\":{\"age\":" + number(f[0], "driver")
                    + ",\"licenceYears\":" + number(f[0], "licence") + ",\"accidents\":" + number(f[0], "accidents") + "}}}";
            HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create(server + "/DecisionService/rest/insurance/car_price")).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(question)).build(), HttpResponse.BodyHandlers.ofString());
            String answer = r.statusCode() != 200 ? "status " + r.statusCode() : r.body().contains("\"possible\":false") ? "no offer" : "price " + number(r.body().replace("\":", " ").replace("\"", ""), "price");
            if (answer.equals(f[1].strip())) same++;
            else if (other++ < 3) System.out.println("  " + f[0].strip() + ": before " + f[1].strip() + ", now " + answer);
        }
        System.out.println("Customers: " + same + " the same answer, " + other + " other");
        System.exit(other == 0 ? 0 : 1);
    }

    static String number(String text, String word) {
        Matcher m = Pattern.compile("\\b" + word + "\\s+(\\d+)").matcher(text);
        return m.find() ? m.group(1) : "0";
    }
}
