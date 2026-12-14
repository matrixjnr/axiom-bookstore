package example.backend.web;

import com.jsgalactic.axiom.context.Middleware;
import java.lang.System.Logger.Level;
import java.util.Objects;

/** Mirrors request logs to the JDK platform logger and echoes duration in {@code Server-Timing}. */
public final class RequestLogging {
  private final System.Logger logger;

  public RequestLogging(System.Logger logger) {
    this.logger = Objects.requireNonNull(logger, "logger");
  }

  public Middleware middleware() {
    return (ctx, next) -> {
      long start = System.nanoTime();
      var response = next.run();
      long micros = (System.nanoTime() - start) / 1_000;
      logger.log(
          Level.INFO,
          () ->
              ctx.execution().requestId()
                  + " "
                  + ctx.method()
                  + " "
                  + ctx.route().path()
                  + " "
                  + response.status()
                  + " "
                  + micros
                  + "us");
      return response.withHeader("Server-Timing", "app;dur=" + micros / 1000.0);
    };
  }
}
