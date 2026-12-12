package com.wikicook.shoppinglist.dto;

import jakarta.validation.constraints.NotNull;

/** Explicit assignment, so retrying a check request never toggles the item back. */
public record UpdateItemCheckedRequest(@NotNull Boolean isChecked) {}
