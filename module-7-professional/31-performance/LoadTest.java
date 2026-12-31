import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;

/**
 * Many users ask the same question, again and again, for some seconds. Then you see how fast the server is.
 * Start: java LoadTest.java RULESET QUESTION-FILE USERS SECONDS     for example: java LoadTest.java loan_git/check_loan question.json 20 10
 */
public class LoadTest {
    static final String SERVER = System.getenv().getOrDefault("ODM_SERVER", "http://localhost:9060");
    static final List<Double> times = new ArrayList<>();                  // milliseconds of every good answer
    static final Map<String, Integer> errors = new TreeMap<>();

    public static void main(String[] args) throws Exception {
        int users = Integer.parseInt(args[2]);
        double seconds = Double.parseDouble(args[3]);
        HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        HttpRequest question = HttpRequest.newBuilder(URI.create(SERVER + "/DecisionService/rest/v1/" + args[0]))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(Files.readString(Path.of(args[1])))).build();

        long start = System.nanoTime(), end = start + (long) (seconds * 1e9);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < users; i++) threads.add(Thread.startVirtualThread(() -> {
            while (System.nanoTime() < end) ask(client, question);
        }));
        for (Thread t : threads) t.join();
        double duration = (System.nanoTime() - start) / 1e9;

        Collections.sort(times);
        System.out.printf(Locale.US, "%d users, %.0f seconds%n", users, seconds);
        System.out.printf(Locale.US, "  answers per second  %.0f%n", times.size() / duration);
        if (!times.isEmpty()) System.out.printf(Locale.US, "  the middle one      %.1f ms%n  95 of 100 under    %.1f ms%n  the slowest         %.1f ms%n",
                times.get(times.size() / 2), times.get((int) (times.size() * 0.95)), times.get(times.size() - 1));
        System.out.printf(Locale.US, "  errors              %d%n", errors.values().stream().mapToInt(n -> n).sum());
        errors.forEach((text, n) -> System.out.println("    " + n + " x " + text));
    }

    static void ask(HttpClient client, HttpRequest question) {
        long t = System.nanoTime();
        String error;
        try {
            HttpResponse<String> r = client.send(question, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() == 200) {
                synchronized (times) { times.add((System.nanoTime() - t) / 1e6); }
                return;
            }
            String[] lines = r.body().split("\\\\n|\\n");                      // a short form: the last line
            error = "status " + r.statusCode() + ": " + lines[lines.length - 1].replaceAll("[\"{}]", "").trim();
        } catch (Exception e) {
            error = e.toString();
        }
        synchronized (errors) { errors.merge(error.length() > 160 ? error.substring(0, 160) : error, 1, Integer::sum); }
        try { Thread.sleep(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
