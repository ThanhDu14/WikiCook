package com.wikicook.admin.dto;

import com.wikicook.admin.domain.RejectionReasonCategory;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BulkModerationRequest(
        @NotEmpty @Size(max = 20) List<@Valid BulkRecipeVersionItem> items,
        @NotNull BulkModerationAction action,
        RejectionReasonCategory reasonCategory,
        @Size(max = 950) String notes) {

    public record BulkRecipeVersionItem(
            @NotNull Long recipeId,
            @NotNull Integer expectedVersion) {
    }

    public enum BulkModerationAction {
        APPROVE,
        REJECT
    }
}
