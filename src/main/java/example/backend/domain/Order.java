package example.backend.domain;

import example.backend.dto.OrderResponse;

/** Persistent order entity. */
public final class Order {
  private final long id;
  private final long bookId;
  private final int quantity;

  private Order(Builder builder) {
    id = builder.id;
    bookId = builder.bookId;
    quantity = builder.quantity;
  }

  public static Builder builder() {
    return new Builder();
  }

  public long id() {
    return id;
  }

  public long bookId() {
    return bookId;
  }

  public int quantity() {
    return quantity;
  }

  public OrderResponse toResponse() {
    return OrderResponse.builder().id(id).bookId(bookId).quantity(quantity).build();
  }

  /** Builder for the persistent entity. */
  public static final class Builder {
    private long id;
    private long bookId;
    private int quantity;

    public Builder id(long value) {
      id = value;
      return this;
    }

    public Builder bookId(long value) {
      bookId = value;
      return this;
    }

    public Builder quantity(int value) {
      quantity = value;
      return this;
    }

    public Order build() {
      return new Order(this);
    }
  }
}
