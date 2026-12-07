package com.wikicook.admin.controller;

import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.dto.TaxonomyLookupsDto;
import com.wikicook.admin.dto.TaxonomyPageDto;
import com.wikicook.admin.dto.TaxonomyStatusRequest;
import com.wikicook.admin.dto.UpsertCategoryOrCuisineRequest;
import com.wikicook.admin.dto.UpsertIngredientRequest;
import com.wikicook.admin.dto.UpsertTagRequest;
import com.wikicook.admin.service.AdminTaxonomyService;
import com.wikicook.common.security.AdministratorOnly;
import com.wikicook.common.security.CurrentAccount;
import com.wikicook.common.security.ModeratorOnly;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for master taxonomy management ({@code US4}, {@code AD08-Taxonomy})
 * and shared allergen/aisle lookups ({@code AD11} & {@code AD08}).
 */
@RestController
@RequestMapping("/api/v1/admin/taxonomies")
@Tag(name = "Taxonomies", description = "Master taxonomy CRUD across Categories, Cuisines, Tags & Ingredients")
public class AdminTaxonomyController {

    private final AdminTaxonomyService taxonomyService;
    private final CurrentAccount currentAccount;

    public AdminTaxonomyController(
            AdminTaxonomyService taxonomyService,
            CurrentAccount currentAccount) {
        this.taxonomyService = taxonomyService;
        this.currentAccount = currentAccount;
    }

    @Operation(summary = "Lấy danh sách quầy siêu thị và chất gây dị ứng chuẩn (AD08 & AD11)")
    @GetMapping("/lookups")
    @ModeratorOnly
    public TaxonomyLookupsDto getLookups() {
        return taxonomyService.getLookups();
    }

    @Operation(summary = "Lấy danh sách phân trang cho 1 trong 4 tab danh mục (AD08)")
    @GetMapping("/{taxonomyType}")
    @AdministratorOnly
    public TaxonomyPageDto listItems(
            @PathVariable String taxonomyType,
            @RequestParam(required = false) @Size(max = 100) String query,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) @Size(max = 15) String kind,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return taxonomyService.listItems(taxonomyType, query, active, kind, page, size);
    }

    @Operation(summary = "Tạo loại món mới (AD08 — Administrator only)")
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @AdministratorOnly
    public TaxonomyItemDto createCategory(@Valid @RequestBody UpsertCategoryOrCuisineRequest request) {
        return taxonomyService.createCategory(currentAccount.id(), request);
    }

    @Operation(summary = "Cập nhật loại món (AD08 — Administrator only)")
    @PutMapping("/categories/{id}")
    @AdministratorOnly
    public TaxonomyItemDto updateCategory(
            @PathVariable long id,
            @Valid @RequestBody UpsertCategoryOrCuisineRequest request) {
        return taxonomyService.updateCategory(id, currentAccount.id(), request);
    }

    @Operation(summary = "Tạo nền ẩm thực mới (AD08 — Administrator only)")
    @PostMapping("/cuisines")
    @ResponseStatus(HttpStatus.CREATED)
    @AdministratorOnly
    public TaxonomyItemDto createCuisine(@Valid @RequestBody UpsertCategoryOrCuisineRequest request) {
        return taxonomyService.createCuisine(currentAccount.id(), request);
    }

    @Operation(summary = "Cập nhật nền ẩm thực (AD08 — Administrator only)")
    @PutMapping("/cuisines/{id}")
    @AdministratorOnly
    public TaxonomyItemDto updateCuisine(
            @PathVariable long id,
            @Valid @RequestBody UpsertCategoryOrCuisineRequest request) {
        return taxonomyService.updateCuisine(id, currentAccount.id(), request);
    }

    @Operation(summary = "Tạo thẻ / dụng cụ / cách nấu mới (AD08 — Administrator only)")
    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    @AdministratorOnly
    public TaxonomyItemDto createTag(@Valid @RequestBody UpsertTagRequest request) {
        return taxonomyService.createTag(currentAccount.id(), request);
    }

    @Operation(summary = "Cập nhật thẻ / dụng cụ / cách nấu (AD08 — Administrator only)")
    @PutMapping("/tags/{id}")
    @AdministratorOnly
    public TaxonomyItemDto updateTag(
            @PathVariable long id,
            @Valid @RequestBody UpsertTagRequest request) {
        return taxonomyService.updateTag(id, currentAccount.id(), request);
    }

    @Operation(summary = "Tạo nguyên liệu chuẩn mới (AD08 — Administrator only)")
    @PostMapping("/ingredients")
    @ResponseStatus(HttpStatus.CREATED)
    @AdministratorOnly
    public TaxonomyItemDto createIngredient(@Valid @RequestBody UpsertIngredientRequest request) {
        return taxonomyService.createIngredient(currentAccount.id(), request);
    }

    @Operation(summary = "Cập nhật nguyên liệu chuẩn, quầy và chất gây dị ứng (AD08 — Administrator only)")
    @PutMapping("/ingredients/{id}")
    @AdministratorOnly
    public TaxonomyItemDto updateIngredient(
            @PathVariable long id,
            @Valid @RequestBody UpsertIngredientRequest request) {
        return taxonomyService.updateIngredient(id, currentAccount.id(), request);
    }

    @Operation(summary = "Vô hiệu hóa hoặc kích hoạt lại mục danh mục (AD08 — Administrator only)")
    @PatchMapping("/{taxonomyType}/{id}/status")
    @AdministratorOnly
    public TaxonomyItemDto changeStatus(
            @PathVariable String taxonomyType,
            @PathVariable long id,
            @Valid @RequestBody TaxonomyStatusRequest request) {
        return taxonomyService.changeStatus(taxonomyType, id, currentAccount.id(), request);
    }

    @Operation(summary = "Xóa cứng mục danh mục chưa từng được sử dụng (AD08 — Administrator only)")
    @DeleteMapping("/{taxonomyType}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @AdministratorOnly
    public void deleteUnusedItem(
            @PathVariable String taxonomyType,
            @PathVariable long id) {
        taxonomyService.deleteUnusedItem(taxonomyType, id, currentAccount.id());
    }
}
