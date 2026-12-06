package com.wikicook.profile.dto;

import com.wikicook.auth.validation.MaxCodePoints;
import jakarta.validation.constraints.NotNull;

/**
 * {@code POST /me/password} (spec 011 FR-027). The passwords are not trimmed (spaces may be part of one) and never
 * printed: {@link #toString()} hides them, and the current one is capped like sign-in ({@code @MaxCodePoints}, 010 R3),
 * not by {@code @Size}. The rules for the new one are applied by {@code PasswordService.validate}.
 */
public record ChangePasswordRequest(
        @NotNull @MaxCodePoints(128) String currentPassword,
        @NotNull String newPassword,
        @NotNull String confirmPassword) {

    @Override
    public String toString() {
        return "ChangePasswordRequest[passwords=****]";
    }
}
