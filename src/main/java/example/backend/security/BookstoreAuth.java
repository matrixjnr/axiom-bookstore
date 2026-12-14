package example.backend.security;

import com.jsgalactic.axiom.context.Middleware;
import com.jsgalactic.axiom.context.SecurityIdentity;
import com.jsgalactic.axiom.error.UnauthorizedException;
import com.jsgalactic.axiom.http.Request;
import com.jsgalactic.axiom.security.Authenticator;
import com.jsgalactic.axiom.security.Security;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import java.util.Set;

/** HTTP Basic authentication: readers browse, admins write, docs users read the specification. */
public final class BookstoreAuth {
  private final Security security;

  public BookstoreAuth(String readerPassword, String adminPassword) {
    var reader = ("reader:" + readerPassword).getBytes(StandardCharsets.UTF_8);
    var admin = ("admin:" + adminPassword).getBytes(StandardCharsets.UTF_8);
    security = Security.of(matching(reader, admin, "bookstore"));
  }

  public Middleware reader() {
    return security.authenticated();
  }

  public Middleware admin() {
    return security.hasRole("admin");
  }

  public static Middleware docs(String password) {
    var expected = ("docs:" + password).getBytes(StandardCharsets.UTF_8);
    Authenticator authenticator =
        new Authenticator() {
          @Override
          public Optional<SecurityIdentity> authenticate(Request request) {
            var header = request.headers().get("Authorization");
            if (header == null || !header.regionMatches(true, 0, "Basic ", 0, 6)) {
              return Optional.empty();
            }
            try {
              var sent = Base64.getDecoder().decode(header.substring(6).trim());
              if (MessageDigest.isEqual(sent, expected)) {
                return Optional.of(new SecurityIdentity("docs", Set.of("docs"), Set.of()));
              }
            } catch (IllegalArgumentException notBase64) {
              // Falls through to the same refusal as a wrong password.
            }
            throw new UnauthorizedException(challenge(), "invalid_credentials");
          }

          @Override
          public String challenge() {
            return "Basic realm=\"docs\", charset=\"UTF-8\"";
          }
        };
    return Security.of(authenticator).hasRole("docs");
  }

  private static Authenticator matching(byte[] reader, byte[] admin, String realm) {
    return new Authenticator() {
      @Override
      public Optional<SecurityIdentity> authenticate(Request request) {
        var header = request.headers().get("Authorization");
        if (header == null || !header.regionMatches(true, 0, "Basic ", 0, 6)) {
          return Optional.empty();
        }
        byte[] sent;
        try {
          sent = Base64.getDecoder().decode(header.substring(6).trim());
        } catch (IllegalArgumentException notBase64) {
          throw new UnauthorizedException(challenge(), "invalid_credentials");
        }
        if (MessageDigest.isEqual(sent, reader)) {
          return Optional.of(new SecurityIdentity("reader", Set.of("reader"), Set.of()));
        }
        if (admin != null && MessageDigest.isEqual(sent, admin)) {
          return Optional.of(new SecurityIdentity("admin", Set.of("admin", "reader"), Set.of()));
        }
        throw new UnauthorizedException(challenge(), "invalid_credentials");
      }

      @Override
      public String challenge() {
        return "Basic realm=\"" + realm + "\", charset=\"UTF-8\"";
      }
    };
  }
}
