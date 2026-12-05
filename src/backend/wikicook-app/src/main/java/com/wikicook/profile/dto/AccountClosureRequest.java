package com.wikicook.profile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * {@code POST /account-closure} (spec 011 FR-037b): the single-use token that spec 010 gave a banned user after the right
 * password, and the word {@code DELETE}. The token is a secret: it is not printed.
 */
public record AccountClosureRequest(@NotBlank String closureToken, @NotNull String confirmation) {

    @Override
    public String toString() {
        return "AccountClosureRequest[closureToken=****]";
    }
}
