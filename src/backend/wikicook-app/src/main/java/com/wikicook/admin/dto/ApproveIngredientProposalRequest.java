package com.wikicook.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ApproveIngredientProposalRequest(
        @Size(max = 100) String canonicalName,
        @NotBlank @Pattern(regexp = "MEAT|SEAFOOD|EGG|DAIRY|HONEY|PLANT|OTHER") String kind,
        Long aisleCategoryId,
        List<Long> allergenIds) {
}
