package com.wikicook.profile.controller;

import com.wikicook.common.security.CurrentAccount;
import com.wikicook.profile.dto.DeleteAccountRequest;
import com.wikicook.profile.service.AccountDeletionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Delete the caller's own account (spec 011 US4). The account and the session come from the token, never from the request. */
@RestController
@RequestMapping("/api/v1/me/deletion")
public class AccountDeletionController {

    private final CurrentAccount current;
    private final AccountDeletionService deletion;

    public AccountDeletionController(CurrentAccount current, AccountDeletionService deletion) {
        this.current = current;
        this.deletion = deletion;
    }

    @Operation(operationId = "deleteMyAccount",
            summary = "Xóa tài khoản của chính mình, ngay lập tức, được hoặc mất cả (FR-031 - FR-038)")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Valid @RequestBody DeleteAccountRequest request) {
        deletion.deleteMine(current.id(), current.sessionId(), request.confirmation());
    }
}
