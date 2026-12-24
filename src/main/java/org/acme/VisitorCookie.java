package org.acme;

import io.vertx.core.http.Cookie;
import io.vertx.core.http.CookieSameSite;
import io.vertx.core.http.HttpServerRequest;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import java.time.Duration;
import java.util.UUID;

/**
 * Gibt jedem Browser eine zufällige Kennung, damit jeder Besucher sein eigenes Regal hat.
 * Das ist keine Anmeldung: Wer das Cookie löscht, beginnt von vorn.
 */
@RequestScoped
public class VisitorCookie {

    static final String NAME = "visitor";
    private static final Duration MAX_AGE = Duration.ofDays(30);

    @Inject
    HttpServerRequest request;

    private String visitor;

    /** Liefert die Kennung des aktuellen Besuchers und legt beim ersten Aufruf eine neue an. */
    public String currentVisitor() {
        if (visitor == null) {
            Cookie cookie = request.getCookie(NAME);
            visitor = cookie != null && isUuid(cookie.getValue()) ? cookie.getValue() : issue();
        }
        return visitor;
    }

    private String issue() {
        String id = UUID.randomUUID().toString();
        request.response().addCookie(Cookie.cookie(NAME, id)
                .setHttpOnly(true)
                .setSecure("https".equals(request.scheme()))
                .setSameSite(CookieSameSite.LAX)
                .setPath("/")
                .setMaxAge(MAX_AGE.toSeconds()));
        return id;
    }

    private static boolean isUuid(String value) {
        try {
            return UUID.fromString(value).toString().equals(value);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
