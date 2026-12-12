package com.wikicook.auth.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * The routes that need no sign-in (research R10). Everything else under {@code /api/**} needs a session, and
 * anything outside {@code /api/**} that is not listed here is refused. A module that adds a public route (for example
 * 060 reading a published recipe) adds it here, so nothing becomes public by accident.
 *
 * <p>Public routes come in two kinds:
 * <ul>
 * <li><b>Bearer ignored</b> ({@link #bearerIgnoredMatcher()}): sign-in, refresh, health, API docs. An expired or wrong
 *     {@code Authorization} header there must not turn the request into a 401, or a client with an expired access
 *     token could never refresh it.
 * <li><b>Optionally signed in</b>: recipe search of 020, the nutrition and allergens of a recipe (090). The public profile pages and avatars of 011 are in the same group. A guest is served without a token; a valid token identifies
 *     the user (so {@code AuthSearchViewer} can apply their dietary profile, 020 R6). Not listed in the first group on
 *     purpose; an invalid token is 401 and the client refreshes once and retries, as for any other route (R12).
 * </ul>
 */
public final class PublicRoutes {

    private static final PathPatternRequestMatcher.Builder PATHS = PathPatternRequestMatcher.withDefaults();

    private static final RequestMatcher BEARER_IGNORED = new OrRequestMatcher(
            // sign-in, register, refresh, verification, password reset, Google: all of /auth except the three that
            // act on the signed-in account
            new AndRequestMatcher(
                    PATHS.matcher("/api/v1/auth/**"),
                    new NegatedRequestMatcher(new OrRequestMatcher(
                            PATHS.matcher("/api/v1/auth/me"),
                            PATHS.matcher("/api/v1/auth/role-notice/**"),
                            PATHS.matcher("/api/v1/auth/reauthenticate"),
                            // asking for the e-mail link needs the session; confirming it does not (another browser)
                            PATHS.matcher("/api/v1/auth/reauth/email-link")))),
            PATHS.matcher("/actuator/health"),
            PATHS.matcher("/actuator/health/**"),
            PATHS.matcher("/v3/api-docs"),
            PATHS.matcher("/v3/api-docs/**"),
            PATHS.matcher("/swagger-ui.html"),
            PATHS.matcher("/swagger-ui/**"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/media/cooksnaps/**"),
            // 011 FR-037b: a banned user has no session; the single-use closureToken in the body is the only key (010 R16)
            PATHS.matcher(HttpMethod.POST, "/api/v1/account-closure"));

    private static final RequestMatcher OPTIONALLY_SIGNED_IN = new OrRequestMatcher(
            // 020: a guest searches recipes (020 acceptance 3.4); a signed-in user gets their dietary profile applied
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/search"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/search/options"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/featured"),
            // 011: the public page of a person and the avatars it shows (FR-005); a guest reads them (US2-6)
            PATHS.matcher(HttpMethod.GET, "/api/v1/profiles/*"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/profiles/*/recipes"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/media/avatars/*"),
            // 060: recipe detail (a guest reads a published recipe, the author also a draft) and its uploaded
            // images GET /api/v1/media/{storageKey}: one segment, so avatars and cooksnaps are not matched here
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/{id:\\d+}"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/media/*"),
            // 060: the wizard's lookup lists (cuisines, units, tags, ...), catalogue data only
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/editor/options"),
            // 070: public recipe reviews
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/*/reviews"),
            // 090: the estimate and the allergen warnings of a recipe page; a signed-in reader gets their own
            // allergens marked (FR-018)
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/*/nutrition"),
            PATHS.matcher(HttpMethod.GET, "/api/v1/recipes/*/allergens"));

    private static final RequestMatcher ALL = new OrRequestMatcher(BEARER_IGNORED, OPTIONALLY_SIGNED_IN);

    private PublicRoutes() {
    }

    /** Every route that may be called without signing in. */
    public static RequestMatcher matcher() {
        return ALL;
    }

    /** The public routes where an {@code Authorization} header is not even looked at. */
    public static RequestMatcher bearerIgnoredMatcher() {
        return BEARER_IGNORED;
    }
}
