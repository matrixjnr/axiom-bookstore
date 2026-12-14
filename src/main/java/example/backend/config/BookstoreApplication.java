package example.backend.config;

import com.jsgalactic.axiom.Axiom;
import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.application.ManagementOptions;
import com.jsgalactic.axiom.context.Middleware;
import com.jsgalactic.axiom.jdbc.Jdbc;
import com.jsgalactic.axiom.metrics.MetricsRegistry;
import com.jsgalactic.axiom.observability.Health;
import example.backend.repository.BookRepository;
import example.backend.repository.JdbcBookRepository;
import example.backend.repository.JdbcOrderRepository;
import example.backend.repository.OrderRepository;
import example.backend.security.BookstoreAuth;
import example.backend.service.BookstoreService;
import example.backend.web.BookController;
import example.backend.web.DocsController;
import example.backend.web.OrderController;
import example.backend.web.RequestLogging;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

/** Composition root: owns the application-owned DataSource and wires every layer together. */
public final class BookstoreApplication {
  private BookstoreApplication() {}

  /** A configured, unstarted application over the supplied DataSource. */
  public static Application create(
      DataSource source, BookstoreAuth auth, Middleware docsAccess) {
    schema(source);
    var app = Axiom.create();
    app.maxRequestBody(16 * 1024);
    app.failureLog(System.getLogger("bookstore"), System.Logger.Level.ERROR);
    app.use(new RequestLogging(System.getLogger("bookstore.requests")).middleware());
    app.metrics(MetricsRegistry.create());
    var jdbc = Jdbc.builder(app, source).maxConnections(4).build().register();
    Health.builder(app).build();
    app.management(ManagementOptions.of(0));

    BookRepository books = new JdbcBookRepository(jdbc.dataSource());
    OrderRepository orders = new JdbcOrderRepository(jdbc.dataSource());
    var service = new BookstoreService(books, orders);
    new BookController(app, service, auth).register();
    new OrderController(app, service, auth).register();
    new DocsController(app, docsAccess).register();
    return app;
  }

  private static void schema(DataSource source) {
    try (Connection connection = source.getConnection();
        Statement statement = connection.createStatement()) {
      statement.execute(
          "CREATE TABLE IF NOT EXISTS books (id BIGINT PRIMARY KEY, title VARCHAR(120) NOT NULL, "
              + "author VARCHAR(200) NOT NULL, published_year INT NOT NULL, "
              + "price DECIMAL(10,2) NOT NULL, "
              + "stock INT NOT NULL)");
      statement.execute(
          "CREATE TABLE IF NOT EXISTS orders (id BIGINT PRIMARY KEY, book_id BIGINT NOT NULL, "
              + "quantity INT NOT NULL)");
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not create the bookstore schema", failure);
    }
  }
}
