package example.backend.repository;

import example.backend.domain.Order;
import java.util.List;
import java.util.Optional;

/** Persistence operations for orders, independent of HTTP and of the service layer. */
public interface OrderRepository {
  /** Atomically reserves stock and records the order. Empty when the book is missing. */
  Optional<Order> place(long bookId, int quantity);

  /** False when the book exists but has insufficient stock. */
  boolean outOfStock(long bookId, int quantity);

  List<Order> findAll();
}
