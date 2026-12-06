package com.wikicook.recipe.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** {@code recipe_ingredients}: one row of the ingredient list; replaced as a set on every save (research R1). */
@Entity
@Table(name = "recipe_ingredients")
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recipe_id", nullable = false, updatable = false)
    private Long recipeId;

    @Column(name = "group_name", length = 60)
    private String groupName;

    @Column(name = "ingredient_id", nullable = false)
    private Long ingredientId;

    @Column(name = "quantity", precision = 10, scale = 3)
    private BigDecimal quantity;

    @Column(name = "unit_id", nullable = false)
    private Long unitId;

    @Column(name = "amount_text", length = 50)
    private String amountText;

    @Column(name = "note", length = 100)
    private String note;

    @Column(name = "is_optional", nullable = false)
    private boolean optional;

    @Column(name = "position", nullable = false)
    private short position;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected RecipeIngredient() {
    }

    public RecipeIngredient(long recipeId, int position, String groupName, long ingredientId, BigDecimal quantity,
                            long unitId, String amountText, String note, boolean optional, Instant now) {
        this.recipeId = recipeId;
        this.position = (short) position;
        this.groupName = groupName;
        this.ingredientId = ingredientId;
        this.quantity = quantity;
        this.unitId = unitId;
        this.amountText = amountText;
        this.note = note;
        this.optional = optional;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public String getGroupName() {
        return groupName;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public Long getUnitId() {
        return unitId;
    }

    public String getAmountText() {
        return amountText;
    }

    public String getNote() {
        return note;
    }

    public boolean isOptional() {
        return optional;
    }

    public int getPosition() {
        return position;
    }
}
