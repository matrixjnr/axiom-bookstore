package example.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jsgalactic.axiom.error.ConflictException;
import com.jsgalactic.axiom.error.ValidationException;
import example.backend.BookstoreApi;
import example.backend.dto.NewBookRequest;
import example.backend.dto.NewOrderRequest;
import example.backend.repository.JdbcBookRepository;
import example.backend.repository.JdbcOrderRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Service rules exercised against a real H2 database, not a fake repository. */
class BookstoreServiceTest {
  @Test
  void createsReadsListsAndOrdersBooks() {
    try (var source = BookstoreApi.dataSource()) {
      var app = BookstoreApi.create(source, "read", "admin", "docs");
      var service =
          new BookstoreService(
              new JdbcBookRepository(source), new JdbcOrderRepository(source));
      try {
        var created =
            service.create(
                NewBookRequest.builder()
                    .title("Dune")
                    .author("Herbert")
                    .year(1965)
                    .price(new BigDecimal("12.50"))
                    .stock(2)
                    .build());
        assertThat(service.find(created.id()).title()).isEqualTo("Dune");
        assertThat(service.list("Herbert")).containsExactly(created);
        assertThat(service.list("Other")).isEmpty();

        var order = service.order(created.id(), NewOrderRequest.builder().quantity(1).build());
        assertThat(order.bookId()).isEqualTo(created.id());
        assertThat(service.find(created.id()).stock()).isEqualTo(1);
        assertThat(service.orders()).containsExactly(order);

        assertThatThrownBy(
                () -> service.order(created.id(), NewOrderRequest.builder().quantity(2).build()))
            .isInstanceOf(ConflictException.class);
        assertThat(service.find(created.id()).stock()).isEqualTo(1);
      } finally {
        app.close();
      }
    }
  }

  @Test
  void rejectsInvalidBodiesBeforeWriting() {
    try (var source = BookstoreApi.dataSource()) {
      var app = BookstoreApi.create(source, "read", "admin", "docs");
      var service =
          new BookstoreService(
              new JdbcBookRepository(source), new JdbcOrderRepository(source));
      try {
        assertThatThrownBy(() -> service.create(NewBookRequest.builder().title(" ").build()))
            .isInstanceOf(ValidationException.class);
        assertThatThrownBy(
                () -> service.order(1, NewOrderRequest.builder().quantity(0).build()))
            .isInstanceOf(ValidationException.class);
        assertThat(service.list(null)).isEmpty();
      } finally {
        app.close();
      }
    }
  }
}
