import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Writes one rule into the open change of Decision Center. Needs ODM 9.6: IBM calls these REST calls "Experimental".
 * java center/Rule.java new NAME FILE        a new rule, its text is in FILE
 * java center/Rule.java change NAME FILE     a new text for the rule
 * java center/Rule.java move NAME FOLDER     into another folder
 * DC_USER and DC_PASSWORD come from the environment: the author of the change. ODM_SERVER: the address of the server.
 */
public class Rule {
    static final String SERVER = env("ODM_SERVER", "http://localhost:9060"), API = SERVER + "/decisioncenter-api/v1";
    static final HttpClient HTTP = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        if (args.length != 3) stop("new NAME FILE, change NAME FILE, or move NAME FOLDER?");
        String name = args[1], service = id(list("/decisionservices"), "insurance-service");
        Map<?, ?> change = null;
        for (Object o : list("/decisionservices/" + service + "/activities")) if (((Map<?, ?>) o).get("status").equals("InProgress")) change = (Map<?, ?>) o;
        if (change == null) stop("There is no open change.");
        String branch = "branchId=" + code((String) change.get("id")), project = id(list("/decisionservices/" + service + "/projects?baselineId=" + code((String) change.get("id"))), "insurance-service");

        // The author said "I am finished"? Then first: back to work.
        for (Object p : (List<?>) change.get("authors")) if (((Map<?, ?>) p).get("status").equals("Finished")) call("POST", "/activities/" + change.get("id") + "/resumework", null);

        String rule = args[0].equals("new") ? null : id(list("/projects/" + project + "/rules?" + branch), name);
        String text = args[0].equals("move") ? null : "{\"name\":" + quote(name) + ",\"definition\":" + quote(Files.readString(Path.of(args[2])).replace("\r", "").strip()) + "}";
        switch (args[0]) {
            case "new" -> call("POST", "/projects/" + project + "/actionrules?" + branch, text);
            case "change" -> call("PUT", "/actionrules/" + rule + "?" + branch, text);
            case "move" -> call("PUT", "/actionrules/" + rule + "/move?" + branch + "&newFolderId=" + code(id(list("/projects/" + project + "/folders?" + branch), args[2])), null);
            default -> stop("new, change or move?");
        }
        call("POST", "/activities/" + change.get("id") + "/finishwork", null);
        System.out.println("OK: " + args[0] + " '" + name + "' in the change '" + change.get("name") + "'");
    }

    // ---- small helpers ----

    static String call(String method, String path, String json) throws Exception {
        if (env("DC_USER", "").isEmpty()) stop("Please set DC_USER and DC_PASSWORD.");
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(API + path)).header("Accept", "application/json")
                .header("Authorization", "Basic " + Base64.getEncoder().encodeToString((env("DC_USER", "") + ":" + env("DC_PASSWORD", "")).getBytes(StandardCharsets.UTF_8)));
        if (json != null) b.header("Content-Type", "application/json;charset=UTF-8");
        HttpResponse<String> r;
        try { r = HTTP.send(b.method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofString()); }
        catch (java.net.ConnectException e) { stop("The server does not answer: " + SERVER); return null; }
        if (r.statusCode() >= 300) stop(method + " " + path + ": status " + r.statusCode() + " " + r.body() + (r.statusCode() == 404 || r.statusCode() == 405 ? "\nIs this server ODM 9.6? Older versions do not have this call." : ""));
        return r.body();
    }

    static List<?> list(String path) throws Exception { return (List<?>) ((Map<?, ?>) new Json(call("GET", path, null)).value()).get("elements"); }

    static String id(List<?> all, String name) {
        for (Object o : all) if (name.equals(((Map<?, ?>) o).get("name"))) return (String) ((Map<?, ?>) o).get("id");
        stop("Not found: " + name); return null;
    }

    static String code(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

    static String quote(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", "\\t") + "\""; }

    static void stop(String why) { System.out.println(why); System.exit(1); }

    static String env(String name, String other) { String v = System.getenv(name); return v == null ? other : v; }

    /** Reads JSON: objects as Map, lists as List, everything else as text. */
    static class Json {
        final String s; int i;
        Json(String t) { s = t; }
        char next() { while (Character.isWhitespace(s.charAt(i))) i++; return s.charAt(i); }
        Object value() {
            char c = next();
            if (c == '{') { Map<String, Object> m = new LinkedHashMap<>(); i++; while (next() != '}') { if (s.charAt(i) == ',') { i++; next(); } String k = text(); next(); i++; m.put(k, value()); } i++; return m; }
            if (c == '[') { List<Object> l = new ArrayList<>(); i++; while (next() != ']') { if (s.charAt(i) == ',') i++; l.add(value()); } i++; return l; }
            if (c == '"') return text();
            int a = i; while (i < s.length() && ",]} \r\n\t".indexOf(s.charAt(i)) < 0) i++;
            return s.substring(a, i);
        }
        String text() {
            StringBuilder b = new StringBuilder(); i++;
            for (; s.charAt(i) != '"'; i++) {
                char c = s.charAt(i);
                if (c == '\\') { c = s.charAt(++i); if (c == 'u') { c = (char) Integer.parseInt(s.substring(i + 1, i + 5), 16); i += 4; } else c = c == 'n' ? '\n' : c == 't' ? '\t' : c == 'r' ? '\r' : c; }
                b.append(c);
            }
            i++; return b.toString();
        }
    }
}
