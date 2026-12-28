import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A small loan application. It has a web page and NO business rules: it asks ODM.
 * Start: java LoanApp.java        then open http://localhost:8085
 * Settings (environment): ODM_URL, and for a server that wants a sign-in: ODM_USER, ODM_PASSWORD
 */
public class LoanApp {
    // The short path has no version numbers, so ODM always uses the newest enabled version.
    static final String ODM_URL = env("ODM_URL", "http://localhost:9060/DecisionService/rest/v1/loan_app/check_loan");
    static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8085), 0);
        server.createContext("/", x -> send(x, 200, "text/html", Files.readString(Path.of("loan.html"))));
        server.createContext("/ask", LoanApp::ask);
        server.start();
        System.out.println("Loan application: http://localhost:8085");
    }

    /** Takes the form, asks ODM, and gives the answer of ODM back to the page. */
    static void ask(HttpExchange x) throws IOException {
        try {
            Map<String, String> f = form(new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(ODM_URL))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json(f)));
            if (!env("ODM_USER", "").isEmpty()) request.header("Authorization", signIn());
            HttpResponse<String> answer = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (answer.statusCode() == 200) {
                System.out.println("Decision " + decisionNumber(answer.body()));
                send(x, 200, "application/json", answer.body());
            } else {
                problem(x, "ODM answered with status " + answer.statusCode());
            }
        } catch (NumberFormatException e) {
            send(x, 400, "application/json", "{\"problem\":\"Please enter whole numbers.\"}");
        } catch (Exception e) {
            problem(x, e.getClass().getSimpleName());
        }
    }

    /** No answer from ODM is NOT a rejection. The customer must see the difference. */
    static void problem(HttpExchange x, String why) throws IOException {
        System.out.println("No decision: " + why);
        send(x, 503, "application/json", "{\"problem\":\"We cannot decide right now. Please try again later.\"}");
    }

    /** User and password come from the environment, never from this file. */
    static String signIn() {
        String user = env("ODM_USER", "") + ":" + env("ODM_PASSWORD", "");
        return "Basic " + Base64.getEncoder().encodeToString(user.getBytes(StandardCharsets.UTF_8));
    }

    /** Every decision of ODM has its own number. We write it down, so that we can find the decision again. */
    static String decisionNumber(String json) {
        Matcher m = Pattern.compile("\"__DecisionID__\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        return m.find() ? m.group(1) : "without a number";
    }

    /** The request for ODM. The first name must be the name of the ruleset parameter: theLoan. */
    static String json(Map<String, String> f) {
        String debts = "";
        for (String key : new String[] {"debt1", "debt2", "debt3"}) {
            int debt = number(f, key);
            if (debt > 0) debts += (debts.isEmpty() ? "" : ",") + "{\"amount\":" + debt + ",\"settled\":false}";
        }
        return "{\"theLoan\":{\"amount\":" + number(f, "amount") + ",\"type\":" + text(f, "type")
                + ",\"borrower\":{\"name\":" + text(f, "name") + ",\"annualIncome\":" + number(f, "income")
                + ",\"country\":" + text(f, "country") + ",\"debts\":[" + debts + "]}}}";
    }

    static int number(Map<String, String> f, String key) { return Integer.parseInt(f.getOrDefault(key, "").trim()); }

    static String text(Map<String, String> f, String key) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : f.getOrDefault(key, "").toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < ' ') b.append(' ');
            else b.append(c);
        }
        return b.append('"').toString();
    }

    static Map<String, String> form(String body) {
        Map<String, String> f = new HashMap<>();
        for (String pair : body.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0) f.put(pair.substring(0, i), URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8));
        }
        return f;
    }

    static void send(HttpExchange x, int status, String type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(status, b.length);
        x.getResponseBody().write(b);
        x.close();
    }

    static String env(String name, String other) { String v = System.getenv(name); return v == null ? other : v; }
}
