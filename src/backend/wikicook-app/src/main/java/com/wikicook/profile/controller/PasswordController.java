package com.wikicook.profile.controller;

import com.wikicook.common.security.CurrentAccount;
import com.wikicook.profile.dto.ChangePasswordRequest;
import com.wikicook.profile.dto.SetPasswordRequest;
import com.wikicook.profile.service.PasswordChangeService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Change the password and set the first one (spec 011 US3, FR-027 - FR-030). The user and the session come from the
 * token, never from the request (FR-006); a suspended or banned account never gets here (spec 010 R1).
 */
@RestController
@RequestMapping("/api/v1/me/password")
public class PasswordController {

    private final CurrentAccount current;
    private final PasswordChangeService passwords;

    public PasswordController(CurrentAccount current, PasswordChangeService passwords) {
        this.current = current;
        this.passwords = passwords;
    }

    @Operation(operationId = "changePassword", summary = "Đổi mật khẩu, giữ phiên hiện tại, đăng xuất phiên khác (FR-027, FR-028)")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void change(@Valid @RequestBody ChangePasswordRequest request) {
        passwords.change(current.id(), current.sessionId(), request);
    }

    @Operation(operationId = "setInitialPassword", summary = "Đặt mật khẩu cho tài khoản chỉ Google, sau khi xác thực lại (FR-029)")
    @PostMapping("/initial")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setInitial(@Valid @RequestBody SetPasswordRequest request) {
        passwords.setInitial(current.id(), current.sessionId(), request);
    }
}
