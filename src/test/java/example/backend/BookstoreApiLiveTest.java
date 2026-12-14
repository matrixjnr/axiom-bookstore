package example.backend;

import static org.assertj.core.api.Assertions.assertThat;

import com.jsgalactic.axiom.application.Application;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

/** The assembled backend over real sockets: auth, CRUD, orders, docs, health and metrics. */
class BookstoreApiLiveTest {
  private static final String READER = basic("reader", "read");
  private static final String ADMIN = basic("admin", "admin");
  private static final String DOCS = basic("docs", "docs");

  @Test
  void servesACompleteBookstoreApi() throws Exception {
    try (var source = BookstoreApi.dataSource()) {
      Application app = BookstoreApi.create(source, "read", "admin", "docs");
      try {
        var server = app.listen(0);
        var base = "http://127.0.0.1:" + server.localAddress().getPort();
        var management =
            "http://127.0.0.1:" + app.managementServer().orElseThrow().localAddress().getPort();
        var http =
            HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

        // Unauthenticated reads are refused; a reader cannot write.
        var unauthenticated = send(http, base + "/books", null, "GET", null);
        assertThat(unauthenticated.statusCode())
            .as(unauthenticated.body())
            .isEqualTo(401);
        assertThat(
                send(
                        http,
                        base + "/books",
                        READER,
                        "POST",
                        "{\"title\":\"Dune\",\"author\":\"Herbert\",\"year\":1965,"
                            + "\"price\":12.50,\"stock\":2}")
                    .statusCode())
            .isEqualTo(403);

        var created =
            send(
                http,
                base + "/books",
                ADMIN,
                "POST",
                "{\"title\":\"Dune\",\"author\":\"Herbert\",\"year\":1965,"
                    + "\"price\":12.50,\"stock\":2}");
        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.headers().firstValue("Location")).isPresent();
        assertThat(created.headers().firstValue("Server-Timing")).isPresent();
        assertThat(created.body()).contains("\"title\":\"Dune\"");
        long id = Long.parseLong(created.body().replaceAll(".*\"id\":(\\d+).*", "$1"));

        assertThat(send(http, base + "/books", READER, "GET", null).body()).contains("Dune");
        assertThat(send(http, base + "/books/" + id, READER, "GET", null).statusCode())
            .isEqualTo(200);
        assertThat(
                send(
                        http,
                        base + "/books",
                        ADMIN,
                        "POST",
                        "{\"title\":\" \",\"author\":\"x\",\"year\":1,\"price\":1,\"stock\":1}")
                    .statusCode())
            .isEqualTo(422);

        var order =
            send(
                http,
                base + "/books/" + id + "/orders",
                READER,
                "POST",
                "{\"quantity\":1}");
        assertThat(order.statusCode()).isEqualTo(201);
        assertThat(send(http, base + "/books/" + id, READER, "GET", null).body())
            .contains("\"stock\":1");
        assertThat(
                send(http, base + "/books/" + id + "/orders", READER, "POST", "{\"quantity\":5}")
                    .statusCode())
            .isEqualTo(409);
        assertThat(send(http, base + "/orders", ADMIN, "GET", null).body()).contains("quantity");

        assertThat(send(http, base + "/openapi.json", null, "GET", null).statusCode())
            .isEqualTo(401);
        var docs = send(http, base + "/openapi.json", DOCS, "GET", null);
        assertThat(docs.statusCode()).isEqualTo(200);
        assertThat(docs.body()).contains("Bookstore API");

        assertThat(send(http, management + "/health/live", null, "GET", null).statusCode())
            .isEqualTo(200);
        var metrics = send(http, management + "/metrics", null, "GET", null);
        assertThat(metrics.statusCode()).isEqualTo(200);
        assertThat(metrics.body()).contains("axiom_");

        app.close();
        server.termination().toCompletableFuture().get(10, TimeUnit.SECONDS);
      } finally {
        app.close();
      }
    }
  }

  private static HttpResponse<String> send(
      HttpClient http, String url, String authorization, String method, String body)
      throws Exception {
    var builder =
        HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(5))
            .header("Accept", "application/json");
    if (authorization != null) {
      builder.header("Authorization", authorization);
    }
    if (body != null) {
      builder.header("Content-Type", "application/json");
    }
    var publisher =
        body == null
            ? HttpRequest.BodyPublishers.noBody()
            : HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8);
    return http.send(
        builder.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString());
  }

  private static String basic(String user, String password) {
    return "Basic "
        + Base64.getEncoder()
            .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
  }
}
