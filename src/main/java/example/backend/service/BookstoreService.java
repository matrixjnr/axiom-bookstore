package example.backend.service;

import static com.jsgalactic.axiom.validation.Rule.maxLength;
import static com.jsgalactic.axiom.validation.Rule.notBlank;
import static com.jsgalactic.axiom.validation.Rule.range;

import com.jsgalactic.axiom.error.ConflictException;
import com.jsgalactic.axiom.error.NotFoundException;
import com.jsgalactic.axiom.validation.Rule;
import com.jsgalactic.axiom.validation.Rules;
import com.jsgalactic.axiom.validation.Validation;
import example.backend.domain.Book;
import example.backend.dto.BookResponse;
import example.backend.dto.NewBookRequest;
import example.backend.dto.NewOrderRequest;
import example.backend.dto.OrderResponse;
import example.backend.repository.BookRepository;
import example.backend.repository.OrderRepository;
import java.util.List;

/**
 * Business rules of the bookstore. It knows nothing about HTTP: controllers map requests to DTOs
 * and call these methods, and exceptions are mapped to problem responses by Axiom.
 */
public final class BookstoreService {
  public static final Rules<NewBookRequest> NEW_BOOK =
      Rules.of(NewBookRequest.class)
          .field("title", NewBookRequest::title, notBlank(), maxLength(120))
          .field("author", NewBookRequest::author, notBlank())
          .field("year", NewBookRequest::year, range(1400, 2100))
          .field(
              "price",
              NewBookRequest::price,
              Rule.check(price -> price.signum() > 0, "required"))
          .field("stock", NewBookRequest::stock, range(0, 10_000));

  public static final Rules<NewOrderRequest> NEW_ORDER =
      Rules.of(NewOrderRequest.class).field("quantity", NewOrderRequest::quantity, range(1, 100));

  private final BookRepository books;
  private final OrderRepository orders;

  public BookstoreService(BookRepository books, OrderRepository orders) {
    this.books = books;
    this.orders = orders;
  }

  public BookResponse create(NewBookRequest request) {
    Validation.require(NEW_BOOK, request);
    var id = System.nanoTime() & 0x7fffffffffffffffL;
    var book =
        Book.builder()
            .id(id)
            .title(request.title())
            .author(request.author())
            .year(request.year())
            .price(request.price())
            .stock(request.stock())
            .build();
    books.save(book);
    return book.toResponse();
  }

  public BookResponse find(long id) {
    return books.findById(id)
        .map(Book::toResponse)
        .orElseThrow(() -> new NotFoundException("book_not_found"));
  }

  public List<BookResponse> list(String author) {
    return books.findAll(author).stream().map(Book::toResponse).toList();
  }

  public OrderResponse order(long bookId, NewOrderRequest request) {
    Validation.require(NEW_ORDER, request);
    if (orders.outOfStock(bookId, request.quantity())) {
      throw new ConflictException("out_of_stock");
    }
    return orders.place(bookId, request.quantity())
        .map(order -> OrderResponse.builder()
            .id(order.id())
            .bookId(order.bookId())
            .quantity(order.quantity())
            .build())
        .orElseThrow(() -> new NotFoundException("book_not_found"));
  }

  public List<OrderResponse> orders() {
    return orders.findAll().stream()
        .map(order -> OrderResponse.builder()
            .id(order.id())
            .bookId(order.bookId())
            .quantity(order.quantity())
            .build())
        .toList();
  }
}
