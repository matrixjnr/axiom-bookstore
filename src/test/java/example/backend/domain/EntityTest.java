package example.backend.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import example.backend.dto.BookResponse;
import example.backend.dto.OrderResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Entities keep persistence state and map to DTOs without exposing setters. */
class EntityTest {
  @Test
  void builderCreatesAnEntityThatMapsToItsDto() {
    var book =
        Book.builder()
            .id(1)
            .title("Dune")
            .author("Herbert")
            .year(1965)
            .price(new BigDecimal("12.50"))
            .stock(3)
            .build();
    assertThat(book.toResponse())
        .isEqualTo(
            BookResponse.builder()
                .id(1)
                .title("Dune")
                .author("Herbert")
                .year(1965)
                .price(new BigDecimal("12.50"))
                .stock(3)
                .build());
  }

  @Test
  void stockCanOnlyBeReducedWithinAvailableStock() {
    var book = Book.builder().id(1).stock(2).build();
    book.reduceStock(1);
    assertThat(book.stock()).isEqualTo(1);
    assertThatIllegalArgumentException().isThrownBy(() -> book.reduceStock(2));
  }

  @Test
  void orderEntityMapsToItsDto() {
    assertThat(Order.builder().id(4).bookId(7).quantity(2).build().toResponse())
        .isEqualTo(new OrderResponse(4, 7, 2));
  }
}
