package example.backend.repository;

import example.backend.domain.Book;
import java.util.List;
import java.util.Optional;

/** Persistence operations for books, independent of HTTP and of the service layer. */
public interface BookRepository {
  long save(Book book);

  Optional<Book> findById(long id);

  List<Book> findAll(String author);

  /** Atomically reduces stock; false when the book is missing or stock is insufficient. */
  boolean reduceStock(long id, int quantity);
}
