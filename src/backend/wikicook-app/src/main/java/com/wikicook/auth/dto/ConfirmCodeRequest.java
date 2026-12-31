package com.wikicook.auth.dto;

import com.wikicook.auth.service.EmailNormalizer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The 6-digit code of the verification e-mail, with the address it was sent to (screen AU03). */
public record ConfirmCodeRequest(@NotBlank @Size(max = 254) String email,
        @NotNull @Pattern(regexp = "[0-9]{6}") String code) {

    public ConfirmCodeRequest {
        email = email == null ? null : EmailNormalizer.normalize(email);
    }

    /** The code must never reach a log line. */
    @Override
    public String toString() {
        return "ConfirmCodeRequest[code=***]";
    }
}
