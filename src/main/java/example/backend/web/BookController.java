package example.backend.web;

import com.jsgalactic.axiom.application.Application;
import com.jsgalactic.axiom.error.NotFoundException;
import com.jsgalactic.axiom.routing.RouteDoc;
import example.backend.dto.BookResponse;
import example.backend.dto.NewBookRequest;
import example.backend.security.BookstoreAuth;
import example.backend.service.BookstoreService;

/** HTTP layer for books: maps requests to DTOs and delegates to the service. */
public final class BookController {
  private final Application app;
  private final BookstoreService service;
  private final BookstoreAuth auth;

  public BookController(Application app, BookstoreService service, BookstoreAuth auth) {
    this.app = app;
    this.service = service;
    this.auth = auth;
  }

  public void register() {
    var list =
        app.get(
            "/books",
            ctx -> ctx.json(service.list(ctx.query("author").orElse(null))),
            auth.reader());
    app.describe(
        list,
        RouteDoc.summary("List books")
            .tags("books")
            .operationId("listBooks")
            .queryParam("author", String.class, "Filter by author", false)
            .response(200, "All books", RouteDoc.listOf(BookResponse.class)));

    var read =
        app.get(
            "/books/:id",
            ctx -> {
              var book = service.find(ctx.pathLong("id"));
              if (book == null) {
                throw new NotFoundException("book_not_found");
              }
              return ctx.json(book);
            },
            auth.reader());
    app.describe(
        read,
        RouteDoc.summary("Read a book")
            .tags("books")
            .operationId("readBook")
            .pathParam("id", long.class, "Book id")
            .response(200, "The book", BookResponse.class)
            .response(404, "No such book"));

    var add =
        app.post(
            "/books",
            ctx -> {
              var created = service.create(ctx.validatedBody(NewBookRequest.class, BookstoreService.NEW_BOOK));
              return ctx.status(201)
                  .json(created)
                  .withLocation("/books/" + created.id());
            },
            auth.admin());
    app.describe(
        add,
        RouteDoc.summary("Add a book")
            .tags("books")
            .operationId("addBook")
            .requestBody(NewBookRequest.class)
            .response(201, "The stored book", BookResponse.class)
            .response(422, "The book is not valid"));
  }
}
