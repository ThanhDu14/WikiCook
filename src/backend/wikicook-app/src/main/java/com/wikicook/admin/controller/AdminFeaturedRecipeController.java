package com.wikicook.admin.controller;

import com.wikicook.admin.dto.CandidateRecipeDto;
import com.wikicook.admin.dto.FeaturedRecipeAdminItemDto;
import com.wikicook.admin.dto.PinFeaturedRecipeRequest;
import com.wikicook.admin.dto.ReorderFeaturedRecipesRequest;
import com.wikicook.admin.service.FeaturedRecipeCurationService;
import com.wikicook.common.security.AdministratorOnly;
import com.wikicook.common.security.CurrentAccount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrator REST endpoints for homepage featured recipe curation ({@code US5}, {@code AD09-Featured}).
 */
@RestController
@RequestMapping("/api/v1/admin/featured-recipes")
@AdministratorOnly
@Tag(name = "Featured Recipes", description = "Administrator curation of homepage featured recipes (1..10)")
public class AdminFeaturedRecipeController {

    private final FeaturedRecipeCurationService curationService;
    private final CurrentAccount currentAccount;

    public AdminFeaturedRecipeController(
            FeaturedRecipeCurationService curationService,
            CurrentAccount currentAccount) {
        this.curationService = curationService;
        this.currentAccount = currentAccount;
    }

    @Operation(summary = "Lấy danh sách công thức nổi bật đang ghim trên trang chủ (AD09)")
    @GetMapping
    public List<FeaturedRecipeAdminItemDto> listFeatured() {
        return curationService.listFeatured();
    }

    @Operation(summary = "Tìm kiếm công thức PUBLISHED chưa ghim để chọn nổi bật (AD09)")
    @GetMapping("/candidates")
    public List<CandidateRecipeDto> searchCandidates(
            @RequestParam(required = false) @Size(max = 100) String query,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {
        return curationService.searchCandidates(query, limit);
    }

    @Operation(summary = "Ghim một công thức đã xuất bản lên trang chủ (AD09)")
    @PostMapping
    public List<FeaturedRecipeAdminItemDto> pinRecipe(@Valid @RequestBody PinFeaturedRecipeRequest request) {
        return curationService.pinRecipe(currentAccount.id(), request);
    }

    @Operation(summary = "Sắp xếp lại thứ tự các công thức nổi bật nguyên tử (AD09)")
    @PutMapping("/order")
    public List<FeaturedRecipeAdminItemDto> reorderRecipes(@Valid @RequestBody ReorderFeaturedRecipesRequest request) {
        return curationService.reorderRecipes(currentAccount.id(), request);
    }

    @Operation(summary = "Gỡ ghim công thức khỏi trang chủ (AD09)")
    @DeleteMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unpinRecipe(@PathVariable long recipeId) {
        curationService.unpinRecipe(recipeId, currentAccount.id());
    }
}
