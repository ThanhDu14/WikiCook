package com.wikicook.nutrition.controller;

import com.wikicook.common.security.CurrentUser;
import com.wikicook.nutrition.dto.RecipeAllergensDto;
import com.wikicook.nutrition.dto.RecipeNutritionDto;
import com.wikicook.nutrition.service.AllergenService;
import com.wikicook.nutrition.service.NutritionReadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public reads of the recipe page (research R14): the stored estimate and the catalogue allergens, as two endpoints
 * so the allergens stay available when the AI part failed (FR-017). A guest may call both (PublicRoutes); a guest's
 * answer is cacheable for 60 s, a signed-in reader's is not stored ({@code no-store}), as it may be personal. The
 * allergens answer differs per reader at one URL, so it varies on {@code Authorization}: without that a browser would
 * give a reader who has just signed in the guest's cached list, with no mark on their own allergens (FR-018).
 * Nothing here calls the AI (FR-003, FR-007).
 */
@RestController
@Validated
@RequestMapping("/api/v1/recipes/{recipeId}")
@Tag(name = "nutrition")
public class RecipeNutritionController {

    /** Worded as in contracts/openapi.yaml. */
    private static final String GUEST = "public, max-age=60";
    private static final String SIGNED_IN = "no-store";

    private final NutritionReadService nutrition;
    private final AllergenService allergens;
    private final ObjectProvider<CurrentUser> currentUser;

    public RecipeNutritionController(NutritionReadService nutrition, AllergenService allergens,
                                     ObjectProvider<CurrentUser> currentUser) {
        this.nutrition = nutrition;
        this.allergens = allergens;
        this.currentUser = currentUser;
    }

    @GetMapping("/nutrition")
    @Operation(operationId = "getRecipeNutrition",
            summary = "Ước tính dinh dưỡng mỗi khẩu phần và nhãn AI (FR-014, FR-015, US1)")
    public ResponseEntity<RecipeNutritionDto> nutrition(@PathVariable @Min(1) long recipeId) {
        Optional<Long> viewer = viewer();
        return ResponseEntity.ok().header(HttpHeaders.CACHE_CONTROL, cacheFor(viewer)).body(nutrition.getForRecipe(recipeId));
    }

    @GetMapping("/allergens")
    @Operation(operationId = "getRecipeAllergens",
            summary = "Cảnh báo dị ứng từ catalogue nguyên liệu (FR-017, FR-018, US4)")
    public ResponseEntity<RecipeAllergensDto> allergens(@PathVariable @Min(1) long recipeId) {
        Optional<Long> viewer = viewer();
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, cacheFor(viewer))
                .varyBy(HttpHeaders.AUTHORIZATION)
                .body(allergens.getForRecipe(recipeId, viewer));
    }

    private static String cacheFor(Optional<Long> viewer) {
        return viewer.isPresent() ? SIGNED_IN : GUEST;
    }

    /** The signed-in reader, or empty for a guest. */
    private Optional<Long> viewer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        CurrentUser user = currentUser.getIfAvailable();
        return user == null ? Optional.empty() : Optional.of(user.id());
    }
}
