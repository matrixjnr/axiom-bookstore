package example.backend.dto;

/** Outgoing representation of an order. */
public record OrderResponse(long id, long bookId, int quantity) {
  public static Builder builder() {
    return new Builder();
  }

  /** Fluent builder for the response DTO. */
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

    public OrderResponse build() {
      return new OrderResponse(id, bookId, quantity);
    }
  }
}
