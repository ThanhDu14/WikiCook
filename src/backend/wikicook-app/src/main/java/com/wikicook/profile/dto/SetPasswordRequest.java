package com.wikicook.profile.dto;

import jakarta.validation.constraints.NotNull;

/** {@code POST /me/password/initial} (spec 011 FR-029): the first password of an account that signs in with Google. */
public record SetPasswordRequest(@NotNull String newPassword, @NotNull String confirmPassword) {

    @Override
    public String toString() {
        return "SetPasswordRequest[passwords=****]";
    }
}
