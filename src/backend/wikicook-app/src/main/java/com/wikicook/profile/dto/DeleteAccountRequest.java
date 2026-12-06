package com.wikicook.profile.dto;

import jakarta.validation.constraints.NotNull;

/** {@code POST /me/deletion} (spec 011 FR-031): the word {@code DELETE}, case sensitive, checked by the service (422 otherwise). */
public record DeleteAccountRequest(@NotNull String confirmation) {
}
