package com.wikicook.nutrition.controller;

import com.wikicook.common.security.AdministratorOnly;
import com.wikicook.common.security.CurrentUser;
import com.wikicook.nutrition.dto.AdminEstimatePageDto;
import com.wikicook.nutrition.dto.AttemptDto;
import com.wikicook.nutrition.dto.HideRequest;
import com.wikicook.nutrition.service.NutritionAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The five endpoints of tag {@code nutrition-admin} (contracts/openapi.yaml), administrators only (FR-027). */
@RestController
@RequestMapping("/api/v1/admin/nutrition")
@AdministratorOnly
@Validated
@Tag(name = "nutrition-admin")
public class NutritionAdminController {

    private final NutritionAdminService service;
    private final CurrentUser currentUser;

    public NutritionAdminController(NutritionAdminService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @Operation(summary = "Danh sách ước tính của công thức PUBLISHED (FR-023)")
    @GetMapping
    public AdminEstimatePageDto list(
            @RequestParam(required = false)
            @Pattern(regexp = "NO_DATA|CALCULATING|AVAILABLE|LOW_CONFIDENCE|FAILED|HIDDEN") String status,
            @RequestParam(required = false) @Size(max = 100) String q,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return service.list(status, q, page, size);
    }

    @Operation(summary = "Lịch sử lượt ước tính trong 30 ngày (NFR-009)")
    @GetMapping("/{recipeId}/attempts")
    public List<AttemptDto> attempts(@PathVariable @Min(1) long recipeId) {
        return service.attempts(recipeId);
    }

    @Operation(summary = "Yêu cầu AI tính lại một lần (FR-024)")
    @PostMapping("/{recipeId}/recalculate")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void recalculate(@PathVariable @Min(1) long recipeId) {
        service.recalculate(recipeId, currentUser.id());
    }

    @Operation(summary = "Ẩn ước tính, bắt buộc lý do (FR-025)")
    @PostMapping("/{recipeId}/hide")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hide(@PathVariable @Min(1) long recipeId, @Valid @RequestBody HideRequest request) {
        service.hide(recipeId, currentUser.id(), request.reason());
    }

    @Operation(summary = "Bỏ ẩn (FR-025)")
    @PostMapping("/{recipeId}/unhide")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unhide(@PathVariable @Min(1) long recipeId) {
        service.unhide(recipeId, currentUser.id());
    }
}
