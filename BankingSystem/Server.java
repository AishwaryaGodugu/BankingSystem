import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.Headers;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class Server {
    private final Bank bank;
    private HttpServer server;

    public Server(Bank bank) {
        this.bank = bank;
    }

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        System.out.println("Starting HTTP server on port " + port);

        // Serve static files from web/ directory (index.html etc.)
        server.createContext("/", (exchange) -> {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.equals("/index.html")) path = "/index.html";
            File f = new File("web" + path);
            if (!f.exists() || f.isDirectory()) {
                File idx = new File("web/index.html");
                if (!idx.exists()) {
                    sendPlain(exchange, 404, "No web files found");
                    return;
                }
                byte[] bytes = Files.readAllBytes(idx.toPath());
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
                return;
            }
            byte[] bytes = Files.readAllBytes(f.toPath());
            exchange.getResponseHeaders().set("Content-Type", guessContentType(f.getName()));
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
        });

        // Register endpoint
        server.createContext("/api/register", (exchange) -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }
            Map<String,Object> body = readJson(exchange);
            String name = (String) body.getOrDefault("name", "");
            String password = (String) body.getOrDefault("password", "");
            double init = body.getOrDefault("initialDeposit", 0.0) instanceof Number
                    ? ((Number) body.get("initialDeposit")).doubleValue() : 0.0;
            try {
                Account acc = bank.createAccount(name, password, init);
                bank.save();
                sendJson(exchange, 200, Map.of("accountNumber", acc.getAccountNumber()));
            } catch (Exception ex) {
                sendJson(exchange, 500, Map.of("error", ex.getMessage()));
            }
        });

        // Login endpoint
        server.createContext("/api/login", (exchange) -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) { sendMethodNotAllowed(exchange); return; }
            Map<String,Object> body = readJson(exchange);
            String accNo = (String) body.getOrDefault("accountNumber", "");
            String password = (String) body.getOrDefault("password", "");
            Account a = bank.authenticate(accNo, password);
            if (a == null) sendJson(exchange, 401, Map.of("error", "Invalid credentials"));
            else sendJson(exchange, 200, Map.of("accountNumber", a.getAccountNumber(), "owner", a.getOwnerName()));
        });

        // /api/accounts/...
        server.createContext("/api/accounts", (exchange) -> {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String[] parts = path.split("/");
            if (parts.length < 4) { sendJson(exchange,404, Map.of("error","Bad request")); return; }
            String acc = parts[3];
            String action = parts.length >=5 ? parts[4] : "";

            try {
                if ("balance".equalsIgnoreCase(action) && "GET".equalsIgnoreCase(method)) {
                    Account a = bank.findAccount(acc);
                    if (a == null) { sendJson(exchange,404, Map.of("error","Account not found")); return; }
                    sendJson(exchange,200, Map.of("balance", a.getBalance()));
                    return;
                } else if ("transactions".equalsIgnoreCase(action) && "GET".equalsIgnoreCase(method)) {
                    Account a = bank.findAccount(acc);
                    if (a == null) { sendJson(exchange,404, Map.of("error","Account not found")); return; }
                    List<String> txs = a.getTransactions().stream().map(Object::toString).collect(Collectors.toList());
                    sendJson(exchange,200, Map.of("transactions", txs));
                    return;
                } else if ("deposit".equalsIgnoreCase(action) && "POST".equalsIgnoreCase(method)) {
                    Map<String,Object> body = readJson(exchange);
                    double amt = ((Number)body.getOrDefault("amount",0)).doubleValue();
                    Account a = bank.findAccount(acc);
                    if (a==null) { sendJson(exchange,404, Map.of("error","Account not found")); return; }
                    a.deposit(amt, "Web deposit");
                    bank.save();
                    sendJson(exchange,200, Map.of("status","ok"));
                    return;
                } else if ("withdraw".equalsIgnoreCase(action) && "POST".equalsIgnoreCase(method)) {
                    Map<String,Object> body = readJson(exchange);
                    double amt = ((Number)body.getOrDefault("amount",0)).doubleValue();
                    Account a = bank.findAccount(acc);
                    if (a==null) { sendJson(exchange,404, Map.of("error","Account not found")); return; }
                    try {
                        a.withdraw(amt, "Web withdrawal");
                        bank.save();
                        sendJson(exchange,200, Map.of("status","ok"));
                    } catch (IllegalArgumentException ex) {
                        sendJson(exchange,400, Map.of("error", ex.getMessage()));
                    }
                    return;
                } else if ("transfer".equalsIgnoreCase(action) && "POST".equalsIgnoreCase(method)) {
                    Map<String,Object> body = readJson(exchange);
                    String to = (String) body.getOrDefault("to", "");
                    double amt = ((Number)body.getOrDefault("amount",0)).doubleValue();
                    Account fromAcc = bank.findAccount(acc);
                    Account toAcc = bank.findAccount(to);
                    if (fromAcc==null || toAcc==null) { sendJson(exchange,404, Map.of("error","One or both accounts not found")); return; }
                    try {
                        fromAcc.transferTo(toAcc, amt, "Web transfer");
                        bank.save();
                        sendJson(exchange,200, Map.of("status","ok"));
                    } catch (IllegalArgumentException ex) {
                        sendJson(exchange,400, Map.of("error", ex.getMessage()));
                    }
                    return;
                } else {
                    sendJson(exchange,404, Map.of("error","Not found"));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                sendJson(exchange,500, Map.of("error", ex.getMessage()));
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("HTTP server listening on http://localhost:" + port);
    }

    public void stop() {
        if (server != null) server.stop(0);
    }

    private static void sendPlain(HttpExchange exchange, int code, String body) throws IOException {
        byte[] b = body.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(code, b.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(b); }
    }
    private static void sendMethodNotAllowed(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(405, -1);
    }

    private static void sendJson(HttpExchange exchange, int code, Map<?,?> obj) throws IOException {
        byte[] bytes = toJson(obj).getBytes("UTF-8");
        Headers h = exchange.getResponseHeaders();
        h.set("Content-Type","application/json; charset=utf-8");
        h.set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
    }

    private static String toJson(Object o) {
        if (o == null) return "null";
        if (o instanceof Map) {
            Map<?,?> m = (Map<?,?>) o;
            return "{" + m.entrySet().stream()
                    .map(e -> "\"" + e.getKey() + "\":" + toJson(e.getValue()))
                    .collect(Collectors.joining(",")) + "}";
        } else if (o instanceof List) {
            List<?> l = (List<?>) o;
            return "[" + l.stream().map(Server::toJson).collect(Collectors.joining(",")) + "]";
        } else if (o instanceof Number) return o.toString();
        else return "\"" + o.toString().replace("\"","\\\"") + "\"";
    }

    private static Map<String,Object> readJson(HttpExchange exchange) throws IOException {
        InputStream in = exchange.getRequestBody();
        String body = new BufferedReader(new InputStreamReader(in, "UTF-8")).lines().collect(Collectors.joining("\n")).trim();
        if (body.isEmpty()) return Map.of();
        Map<String,Object> map = new HashMap<>();
        String s = body.trim();
        if (s.startsWith("{") && s.endsWith("}")) s = s.substring(1, s.length()-1);
        String[] parts = s.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String p : parts) {
            String[] kv = p.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)",2);
            if (kv.length<2) continue;
            String key = kv[0].trim().replaceAll("^\"|\"$","");
            String val = kv[1].trim();
            if (val.startsWith("\"") && val.endsWith("\"")) {
                map.put(key, val.substring(1, val.length()-1));
            } else if (val.matches("-?\\d+(\\.\\d+)?")) {
                if (val.contains(".")) map.put(key, Double.parseDouble(val));
                else map.put(key, Long.parseLong(val));
            } else {
                map.put(key, val);
            }
        }
        return map;
    }

    private static String guessContentType(String name) {
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".js")) return "application/javascript";
        if (name.endsWith(".css")) return "text/css";
        if (name.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }
}
