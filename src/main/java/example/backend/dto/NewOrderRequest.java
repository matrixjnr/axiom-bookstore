package example.backend.dto;

/** Incoming representation for placing an order. */
public record NewOrderRequest(int quantity) {
  public static Builder builder() {
    return new Builder();
  }

  /** Fluent builder for the request DTO. */
  public static final class Builder {
    private int quantity;

    public Builder quantity(int value) {
      quantity = value;
      return this;
    }

    public NewOrderRequest build() {
      return new NewOrderRequest(quantity);
    }
  }
}
