package example.backend.dto;

import java.math.BigDecimal;

/** Incoming representation for creating a book. */
public record NewBookRequest(String title, String author, int year, BigDecimal price, int stock) {
  public static Builder builder() {
    return new Builder();
  }

  /** Fluent builder for the request DTO. */
  public static final class Builder {
    private String title;
    private String author;
    private int year;
    private BigDecimal price;
    private int stock;

    public Builder title(String value) {
      title = value;
      return this;
    }

    public Builder author(String value) {
      author = value;
      return this;
    }

    public Builder year(int value) {
      year = value;
      return this;
    }

    public Builder price(BigDecimal value) {
      price = value;
      return this;
    }

    public Builder stock(int value) {
      stock = value;
      return this;
    }

    public NewBookRequest build() {
      return new NewBookRequest(title, author, year, price, stock);
    }
  }
}
