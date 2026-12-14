package example.backend.repository;

import example.backend.domain.Book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** JDBC implementation over an application-owned DataSource; no framework types beyond JDBC. */
public final class JdbcBookRepository implements BookRepository {
  private final DataSource source;

  public JdbcBookRepository(DataSource source) {
    this.source = source;
  }

  @Override
  public long save(Book book) {
    try (var connection = source.getConnection();
        var statement =
            connection.prepareStatement(
                "INSERT INTO books (id, title, author, published_year, price, stock) "
                    + "VALUES (?, ?, ?, ?, ?, ?)")) {
      statement.setLong(1, book.id());
      statement.setString(2, book.title());
      statement.setString(3, book.author());
      statement.setInt(4, book.year());
      statement.setBigDecimal(5, book.price());
      statement.setInt(6, book.stock());
      statement.executeUpdate();
      return book.id();
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not store the book", failure);
    }
  }

  @Override
  public Optional<Book> findById(long id) {
    try (var connection = source.getConnection();
        var statement = connection.prepareStatement("SELECT * FROM books WHERE id = ?")) {
      statement.setLong(1, id);
      try (var result = statement.executeQuery()) {
        return result.next() ? Optional.of(read(result)) : Optional.empty();
      }
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not read the book", failure);
    }
  }

  @Override
  public List<Book> findAll(String author) {
    var all = new ArrayList<Book>();
    var sql = author == null ? "SELECT * FROM books" : "SELECT * FROM books WHERE author = ?";
    try (var connection = source.getConnection();
        var statement = connection.prepareStatement(sql)) {
      if (author != null) {
        statement.setString(1, author);
      }
      try (var result = statement.executeQuery()) {
        while (result.next()) {
          all.add(read(result));
        }
      }
      return List.copyOf(all);
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not list books", failure);
    }
  }

  @Override
  public boolean reduceStock(long id, int quantity) {
    try (var connection = source.getConnection();
        var statement =
            connection.prepareStatement(
                "UPDATE books SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
      statement.setInt(1, quantity);
      statement.setLong(2, id);
      statement.setInt(3, quantity);
      return statement.executeUpdate() == 1;
    } catch (SQLException failure) {
      throw new IllegalStateException("Could not reduce stock", failure);
    }
  }

  private static Book read(ResultSet result) throws SQLException {
    return Book.builder()
        .id(result.getLong("id"))
        .title(result.getString("title"))
        .author(result.getString("author"))
        .year(result.getInt("published_year"))
        .price(result.getBigDecimal("price"))
        .stock(result.getInt("stock"))
        .build();
  }
}
