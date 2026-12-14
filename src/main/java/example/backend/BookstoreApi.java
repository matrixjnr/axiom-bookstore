package example.backend;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.lifecycle.Server;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import example.backend.config.BookstoreApplication;
import example.backend.security.BookstoreAuth;
import java.util.UUID;

/** Entry point: starts the bookstore on port 8080 with real H2 and HikariCP providers. */
public final class BookstoreApi {
  private BookstoreApi() {}

  /** Creates the application-owned in-memory H2 pool. */
  public static HikariDataSource dataSource() {
    var config = new HikariConfig();
    config.setJdbcUrl("jdbc:h2:mem:bookstore-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    config.setDriverClassName("org.h2.Driver");
    config.setUsername("sa");
    config.setMaximumPoolSize(4);
    return new HikariDataSource(config);
  }

  /** Builds an unstarted application; tests use this with their own DataSource. */
  public static Application create(
      HikariDataSource source, String reader, String admin, String docs) {
    var auth = new BookstoreAuth(reader, admin);
    return BookstoreApplication.create(source, auth, BookstoreAuth.docs(docs));
  }

  public static void main(String[] args) throws Exception {
    var reader = System.getenv().getOrDefault("BOOKSTORE_READER_PASSWORD", "read-dev");
    var admin = System.getenv().getOrDefault("BOOKSTORE_ADMIN_PASSWORD", "admin-dev");
    var docs = System.getenv().getOrDefault("BOOKSTORE_DOCS_PASSWORD", "docs-dev");
    try (var source = dataSource()) {
      var app = create(source, reader, admin, docs).closeOnJvmShutdown();
      Server server = app.listen(8080);
      System.out.println("Bookstore on http://127.0.0.1:" + server.localAddress().getPort());
      System.out.println(
          "Management on http://127.0.0.1:"
              + app.managementServer().orElseThrow().localAddress().getPort());
      server.termination().toCompletableFuture().join();
    }
  }
}
