package co.talksign;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/** Offline Talksign API on 127.0.0.1 (JDK HttpServer). */
final class FakeApi implements AutoCloseable {
    static final class Req {
        final String method;
        final String path;
        final String rawPath;
        final String query;
        final Headers headers;
        final byte[] body;

        Req(String method, String path, String rawPath, String query, Headers headers, byte[] body) {
            this.method = method;
            this.path = path;
            this.rawPath = rawPath;
            this.query = query;
            this.headers = headers;
            this.body = body;
        }

        String header(String name) {
            return headers.getFirst(name);
        }

        String bodyText() {
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    static final class Res {
        int status = 200;
        String body = "";
        String contentType = "application/json";
        Map<String, String> headers = Map.of();
        long delayMs;

        static Res json(int status, String body) {
            Res r = new Res();
            r.status = status;
            r.body = body;
            return r;
        }

        Res header(String k, String v) {
            headers = Map.of(k, v);
            return this;
        }
    }

    final List<Req> requests = new CopyOnWriteArrayList<>();
    final List<Duration> sleeps = new CopyOnWriteArrayList<>();
    private final HttpServer server;

    FakeApi(Function<Req, Res> handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", ex -> {
            Req req = new Req(ex.getRequestMethod(), ex.getRequestURI().getPath(), ex.getRequestURI().getRawPath(),
                    ex.getRequestURI().getRawQuery(), ex.getRequestHeaders(), ex.getRequestBody().readAllBytes());
            requests.add(req);
            Res res = handler.apply(req);
            if (res.delayMs > 0) {
                try {
                    Thread.sleep(res.delayMs);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            byte[] out = res.body.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", res.contentType);
            res.headers.forEach((k, v) -> ex.getResponseHeaders().set(k, v));
            ex.sendResponseHeaders(res.status, out.length == 0 ? -1 : out.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(out);
            } catch (IOException ignored) {
                // client went away (timeout tests)
            }
        });
        server.start();
    }

    String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    Talksign.Builder client() {
        return Talksign.builder().apiKey("sk-test-fake").baseUrl(url()).sleeper(sleeps::add);
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
