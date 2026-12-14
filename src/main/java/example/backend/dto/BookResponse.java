package example.backend.dto;

import java.math.BigDecimal;

/** Outgoing representation of a book. */
public record BookResponse(
    long id, String title, String author, int year, BigDecimal price, int stock) {
  public static Builder builder() {
    return new Builder();
  }

  /** Fluent builder for the response DTO. */
  public static final class Builder {
    private long id;
    private String title;
    private String author;
    private int year;
    private BigDecimal price;
    private int stock;

    public Builder id(long value) {
      id = value;
      return this;
    }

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

    public BookResponse build() {
      return new BookResponse(id, title, author, year, price, stock);
    }
  }
}
