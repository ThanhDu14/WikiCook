package com.wikicook.profile.controller;

import com.wikicook.profile.dto.AccountClosureRequest;
import com.wikicook.profile.service.AccountDeletionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * A banned user closes the account (spec 011 FR-037b, spec 010 R16). A public route: there is no session, and the single-use
 * {@code closureToken} in the body is the only thing that opens it. It is not a bearer for any other API.
 */
@RestController
@RequestMapping("/api/v1/account-closure")
public class AccountClosureController {

    private final AccountDeletionService deletion;

    public AccountClosureController(AccountDeletionService deletion) {
        this.deletion = deletion;
    }

    @Operation(operationId = "closeBannedAccount",
            summary = "Tài khoản bị cấm tự xóa bằng closureToken, không cần phiên (FR-037b, 010 R16)")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void close(@Valid @RequestBody AccountClosureRequest request) {
        deletion.closeBanned(request.closureToken(), request.confirmation());
    }
}
