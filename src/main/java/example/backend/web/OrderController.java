package example.backend.web;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.routing.RouteDoc;
import example.backend.dto.NewOrderRequest;
import example.backend.dto.OrderResponse;
import example.backend.security.BookstoreAuth;
import example.backend.service.BookstoreService;

/** HTTP layer for orders. */
public final class OrderController {
  private final Application app;
  private final BookstoreService service;
  private final BookstoreAuth auth;

  public OrderController(Application app, BookstoreService service, BookstoreAuth auth) {
    this.app = app;
    this.service = service;
    this.auth = auth;
  }

  public void register() {
    var place =
        app.post(
            "/books/:id/orders",
            ctx ->
                ctx.status(201)
                    .json(service.order(ctx.pathLong("id"),
                        ctx.validatedBody(NewOrderRequest.class, BookstoreService.NEW_ORDER))),
            auth.reader());
    app.describe(
        place,
        RouteDoc.summary("Order a book")
            .tags("orders")
            .operationId("placeOrder")
            .pathParam("id", long.class, "Book id")
            .requestBody(NewOrderRequest.class)
            .response(201, "The placed order", OrderResponse.class)
            .response(409, "Not enough stock"));

    var list =
        app.get("/orders", ctx -> ctx.json(service.orders()), auth.admin());
    app.describe(
        list,
        RouteDoc.summary("List orders")
            .tags("orders")
            .operationId("listOrders")
            .response(200, "All orders", RouteDoc.listOf(OrderResponse.class)));
  }
}
