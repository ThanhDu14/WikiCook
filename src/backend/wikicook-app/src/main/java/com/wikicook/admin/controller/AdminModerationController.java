package com.wikicook.admin.controller;

import com.wikicook.admin.dto.ApproveRecipeRequest;
import com.wikicook.admin.dto.ArchivePublishedRecipeRequest;
import com.wikicook.admin.dto.BulkModerationRequest;
import com.wikicook.admin.dto.BulkModerationResultDto;
import com.wikicook.admin.dto.ModerationQueuePageDto;
import com.wikicook.admin.dto.ModerationResultDto;
import com.wikicook.admin.dto.PublishedRecipePageDto;
import com.wikicook.admin.dto.RecipeModerationDetailDto;
import com.wikicook.admin.dto.RejectRecipeRequest;
import com.wikicook.admin.dto.RequestRevisionRequest;
import com.wikicook.admin.service.RecipeModerationService;
import com.wikicook.common.security.AdministratorOnly;
import com.wikicook.common.security.CurrentAccount;
import com.wikicook.common.security.ModeratorOnly;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for the pending recipe and revision moderation queue ({@code US1}, {@code AD02}–{@code AD04})
 * and Administrator published recipe takedown ({@code AD01}).
 */
@RestController
@RequestMapping("/api/v1/admin/moderation/recipes")
@Tag(name = "Recipe Moderation", description = "Pending recipe & revision moderation queue and published takedown")
public class AdminModerationController {

    private final RecipeModerationService moderationService;
    private final CurrentAccount currentAccount;

    public AdminModerationController(RecipeModerationService moderationService, CurrentAccount currentAccount) {
        this.moderationService = moderationService;
        this.currentAccount = currentAccount;
    }

    @Operation(summary = "Lấy danh sách hàng đợi công thức chờ duyệt FIFO (AD02)")
    @GetMapping
    @ModeratorOnly
    public ModerationQueuePageDto listQueue(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return moderationService.listQueue(currentAccount.id(), page, size);
    }

    @Operation(summary = "Tìm kiếm công thức đã xuất bản để lưu trữ (AD01 — Administrator only)")
    @GetMapping("/published")
    @AdministratorOnly
    public PublishedRecipePageDto listPublished(
            @RequestParam(defaultValue = "") @Size(max = 100) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        return moderationService.listPublishedRecipes(q, page, size);
    }

    @Operation(summary = "Xem chi tiết công thức chờ duyệt kèm so sánh thay đổi (AD03)")
    @GetMapping("/{recipeId}")
    @ModeratorOnly
    public RecipeModerationDetailDto getDetail(@PathVariable long recipeId) {
        return moderationService.getDetail(recipeId, currentAccount.id());
    }

    @Operation(summary = "Phê duyệt và xuất bản công thức (AD03)")
    @PostMapping("/{recipeId}/approve")
    @ModeratorOnly
    public ModerationResultDto approve(
            @PathVariable long recipeId,
            @Valid @RequestBody ApproveRecipeRequest request) {
        return moderationService.approveRecipe(recipeId, currentAccount.id(), request);
    }

    @Operation(summary = "Từ chối công thức kèm lý do bắt buộc (AD04)")
    @PostMapping("/{recipeId}/reject")
    @ModeratorOnly
    public ModerationResultDto reject(
            @PathVariable long recipeId,
            @Valid @RequestBody RejectRecipeRequest request) {
        return moderationService.rejectRecipe(recipeId, currentAccount.id(), request);
    }

    @Operation(summary = "Yêu cầu tác giả chỉnh sửa công thức kèm hướng dẫn (AD04)")
    @PostMapping("/{recipeId}/request-revision")
    @ModeratorOnly
    public ModerationResultDto requestRevision(
            @PathVariable long recipeId,
            @Valid @RequestBody RequestRevisionRequest request) {
        return moderationService.requestRevision(recipeId, currentAccount.id(), request);
    }

    @Operation(summary = "Lưu trữ (gỡ bỏ mềm) công thức đã xuất bản (AD01 — Administrator only)")
    @PostMapping("/{recipeId}/archive")
    @AdministratorOnly
    public ModerationResultDto archivePublished(
            @PathVariable long recipeId,
            @Valid @RequestBody ArchivePublishedRecipeRequest request) {
        return moderationService.archivePublishedRecipe(recipeId, currentAccount.id(), request);
    }

    @Operation(
            summary = "Duyệt hoặc từ chối hàng loạt tối đa 20 công thức (AD02)",
            description = "Thực thi nguyên tử (all-or-nothing) trong một transaction duy nhất: "
                    + "nếu bất kỳ công thức nào trong lô gặp xung đột phiên bản (409 MODERATION_CONFLICT) "
                    + "hoặc vi phạm tự duyệt (403 SELF_MODERATION_FORBIDDEN), toàn bộ lô sẽ được hoàn tác.")
    @PostMapping("/bulk")
    @ModeratorOnly
    public BulkModerationResultDto bulkModerate(@Valid @RequestBody BulkModerationRequest request) {
        return moderationService.bulkModerate(currentAccount.id(), request);
    }
}
