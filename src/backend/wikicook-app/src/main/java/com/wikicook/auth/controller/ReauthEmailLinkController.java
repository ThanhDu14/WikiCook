package com.wikicook.auth.controller;

import com.wikicook.auth.dto.ConfirmTokenRequest;
import com.wikicook.auth.service.ReauthEmailLinkService;
import com.wikicook.common.security.CurrentAccount;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Re-authentication of a Google-only account by e-mail link (contracts/openapi.yaml, FR-022b). The request needs the
 * bearer; the confirmation is public because the link may be opened in another browser (see {@code PublicRoutes}).
 */
@RestController
@RequestMapping("/api/v1/auth/reauth/email-link")
public class ReauthEmailLinkController {

    private final ReauthEmailLinkService links;
    private final CurrentAccount current;

    public ReauthEmailLinkController(ReauthEmailLinkService links, CurrentAccount current) {
        this.links = links;
        this.current = current;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void request() {
        links.requestLink(current.id(), current.sessionId());
    }

    @PostMapping("/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@Valid @RequestBody ConfirmTokenRequest request) {
        links.confirm(request.token());
    }
}
