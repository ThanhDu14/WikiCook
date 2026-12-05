package com.wikicook.admin.dto;

import com.wikicook.admin.domain.RejectionReasonCategory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RejectRecipeRequest(
        @NotNull Integer expectedVersion,
        Long revisionId,
        Integer expectedRevisionVersion,
        @NotNull RejectionReasonCategory reasonCategory,
        @Size(max = 950) String notes) {
}
