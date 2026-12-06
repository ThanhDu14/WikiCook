package com.wikicook.admin.controller;

import com.wikicook.admin.dto.ApproveIngredientProposalRequest;
import com.wikicook.admin.dto.IngredientProposalPageDto;
import com.wikicook.admin.dto.MergeIngredientProposalRequest;
import com.wikicook.admin.dto.RejectIngredientProposalRequest;
import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.service.IngredientProposalService;
import com.wikicook.common.security.CurrentAccount;
import com.wikicook.common.security.ModeratorOnly;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for proposed ingredient triage ({@code AD11-IngredientProposals}, {@code 060 FR-007}).
 */
@RestController
@RequestMapping("/api/v1/admin/ingredient-proposals")
@ModeratorOnly
@Tag(name = "Ingredient Proposals", description = "Moderator triage queue for user-proposed ingredients")
public class AdminIngredientProposalController {

    private final IngredientProposalService proposalService;
    private final CurrentAccount currentAccount;

    public AdminIngredientProposalController(
            IngredientProposalService proposalService,
            CurrentAccount currentAccount) {
        this.proposalService = proposalService;
        this.currentAccount = currentAccount;
    }

    @Operation(summary = "Lấy hàng đợi nguyên liệu đề xuất từ trình soạn công thức (AD11)")
    @GetMapping
    public IngredientProposalPageDto listProposals(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return proposalService.listProposals(page, size);
    }

    @Operation(summary = "Duyệt nguyên liệu đề xuất thành nguyên liệu chuẩn (AD11)")
    @PostMapping("/{proposalId}/approve")
    public TaxonomyItemDto approve(
            @PathVariable long proposalId,
            @Valid @RequestBody ApproveIngredientProposalRequest request) {
        return proposalService.approveProposal(proposalId, currentAccount.id(), request);
    }

    @Operation(summary = "Gộp nguyên liệu đề xuất vào một nguyên liệu chuẩn có sẵn (AD11)")
    @PostMapping("/{proposalId}/merge")
    public TaxonomyItemDto merge(
            @PathVariable long proposalId,
            @Valid @RequestBody MergeIngredientProposalRequest request) {
        return proposalService.mergeProposal(proposalId, currentAccount.id(), request);
    }

    @Operation(summary = "Từ chối nguyên liệu đề xuất và yêu cầu chỉnh sửa công thức liên quan (AD11)")
    @PostMapping("/{proposalId}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(
            @PathVariable long proposalId,
            @Valid @RequestBody RejectIngredientProposalRequest request) {
        proposalService.rejectProposal(proposalId, currentAccount.id(), request);
    }
}
