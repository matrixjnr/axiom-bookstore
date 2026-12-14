package example.backend.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** DTO builders produce immutable records with the supplied values. */
class BuilderTest {
  @Test
  void buildsBookDtos() {
    var request =
        NewBookRequest.builder()
            .title("Dune")
            .author("Herbert")
            .year(1965)
            .price(new BigDecimal("12.50"))
            .stock(3)
            .build();
    var response =
        BookResponse.builder()
            .id(7)
            .title(request.title())
            .author(request.author())
            .year(request.year())
            .price(request.price())
            .stock(request.stock())
            .build();
    assertThat(response)
        .isEqualTo(new BookResponse(7, "Dune", "Herbert", 1965, new BigDecimal("12.50"), 3));
  }

  @Test
  void buildsOrderDtos() {
    assertThat(NewOrderRequest.builder().quantity(2).build()).isEqualTo(new NewOrderRequest(2));
    assertThat(OrderResponse.builder().id(1).bookId(7).quantity(2).build())
        .isEqualTo(new OrderResponse(1, 7, 2));
  }
}
