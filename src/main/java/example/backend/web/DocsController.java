package example.backend.web;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.context.Middleware;
import com.jsgalactic.axiom.openapi.OpenApi;
import com.jsgalactic.axiom.openapi.SecurityScheme;
import com.jsgalactic.axiom.openapi.ui.SwaggerUi;
import example.backend.dto.NewBookRequest;
import example.backend.dto.NewOrderRequest;
import example.backend.service.BookstoreService;

/** OpenAPI document and Swagger UI, both behind the docs middleware. */
public final class DocsController {
  private final Application app;
  private final Middleware docsAccess;

  public DocsController(Application app, Middleware docsAccess) {
    this.app = app;
    this.docsAccess = docsAccess;
  }

  public void register() {
    var openApi =
        OpenApi.builder("Bookstore API", "1.0.0")
            .description("A complete bookstore backend built with Axiom.")
            .securityScheme("basic", SecurityScheme.basic())
            .rules(NewBookRequest.class, BookstoreService.NEW_BOOK)
            .rules(NewOrderRequest.class, BookstoreService.NEW_ORDER)
            .build();
    openApi.serve(app, "/openapi.json", docsAccess);
    openApi.serveSwagger(app, "/swagger.json", docsAccess);
    SwaggerUi.builder()
        .spec("OpenAPI 3.1", "/openapi.json")
        .spec("Swagger 2.0", "/swagger.json")
        .build()
        .register(app, docsAccess);
  }
}
