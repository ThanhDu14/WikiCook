package com.wikicook.recipe.domain;

/** The six wizard steps (data-model 2); {@link #number()} is what {@code last_wizard_step} and issues carry. */
public enum WizardStep {
    GENERAL(1), INGREDIENTS(2), EQUIPMENT(3), STEPS(4), VIDEO(5), REVIEW(6);

    private final int number;

    WizardStep(int number) {
        this.number = number;
    }

    public int number() {
        return number;
    }
}
