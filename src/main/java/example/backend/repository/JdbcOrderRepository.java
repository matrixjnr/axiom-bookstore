package example.backend.repository;

import example.backend.domain.Order;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** JDBC implementation that places an order in one local transaction. */
public final class JdbcOrderRepository implements OrderRepository {
  private final DataSource source;

  public JdbcOrderRepository(DataSource source) {
    this.source = source;
  }

  @Override
  public Optional<Order> place(long bookId, int quantity) {
    try (var connection = source.getConnection()) {
      connection.setAutoCommit(false);
      try {
        int available = stock(connection, bookId);
        if (available < 0) {
          connection.rollback();
          return Optional.empty();
        }
        if (available < quantity) {
          connection.rollback();
          return Optional.empty(); // the service checks outOfStock to choose the problem code
        }
        try (var update =
            connection.prepareStatement("UPDATE books SET stock = stock - ? WHERE id = ?")) {
          update.setInt(1, quantity);
          update.setLong(2, bookId);
          update.executeUpdate();
        }
        long id = System.nanoTime() & 0x7fffffffffffffffL;
        try (var insert =
            connection.prepareStatement(
                "INSERT INTO orders (id, book_id, quantity) VALUES (?, ?, ?)")) {
          insert.setLong(1, id);
          insert.setLong(2, bookId);
          insert.setInt(3, quantity);
          insert.executeUpdate();
        }
        connection.commit();
        return Optional.of(Order.builder().id(id).bookId(bookId).quantity(quantity).build());
      } catch (SQLException | RuntimeException failure) {
        connection.rollback();
        throw failure;
      }
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not place the order", failure);
    }
  }

  @Override
  public boolean outOfStock(long bookId, int quantity) {
    try (var connection = source.getConnection()) {
      int available = stock(connection, bookId);
      return available >= 0 && available < quantity;
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not check stock", failure);
    }
  }

  @Override
  public List<Order> findAll() {
    var all = new ArrayList<Order>();
    try (var connection = source.getConnection();
        var statement = connection.prepareStatement("SELECT * FROM orders");
        var result = statement.executeQuery()) {
      while (result.next()) {
        all.add(
            Order.builder()
                .id(result.getLong("id"))
                .bookId(result.getLong("book_id"))
                .quantity(result.getInt("quantity"))
                .build());
      }
      return List.copyOf(all);
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not list orders", failure);
    }
  }

  private static int stock(Connection connection, long bookId) throws SQLException {
    try (var statement = connection.prepareStatement("SELECT stock FROM books WHERE id = ?")) {
      statement.setLong(1, bookId);
      try (var result = statement.executeQuery()) {
        return result.next() ? result.getInt(1) : -1;
      }
    }
  }
}
