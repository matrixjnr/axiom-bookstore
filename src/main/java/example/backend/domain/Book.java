package example.backend.domain;

import example.backend.dto.BookResponse;
import java.math.BigDecimal;

/** Persistent book entity; the web layer maps it to a {@link BookResponse} DTO. */
public final class Book {
  private final long id;
  private final String title;
  private final String author;
  private final int year;
  private final BigDecimal price;
  private int stock;

  private Book(Builder builder) {
    id = builder.id;
    title = builder.title;
    author = builder.author;
    year = builder.year;
    price = builder.price;
    stock = builder.stock;
  }

  public static Builder builder() {
    return new Builder();
  }

  public long id() {
    return id;
  }

  public String title() {
    return title;
  }

  public String author() {
    return author;
  }

  public int year() {
    return year;
  }

  public BigDecimal price() {
    return price;
  }

  public int stock() {
    return stock;
  }

  public void reduceStock(int quantity) {
    if (quantity < 1 || quantity > stock) {
      throw new IllegalArgumentException("Not enough stock");
    }
    stock -= quantity;
  }

  public BookResponse toResponse() {
    return BookResponse.builder()
        .id(id)
        .title(title)
        .author(author)
        .year(year)
        .price(price)
        .stock(stock)
        .build();
  }

  /** Builder for the persistent entity. */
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

    public Book build() {
      return new Book(this);
    }
  }
}
