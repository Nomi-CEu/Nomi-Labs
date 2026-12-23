package com.nomiceu.nomilabs.gregtech.mixinhelper;

import java.util.Comparator;
import java.util.Objects;
import java.util.Set;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.groovyscript.api.GroovyBlacklist;
import com.nomiceu.nomilabs.NomiLabs;
import com.nomiceu.nomilabs.util.LabsSide;

import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.category.GTRecipeCategory;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

/**
 * A definition for the index of this recipe.
 * <p>
 * Recipes are sorted, <i>stably</i>, according to primary and secondary indices.<br>
 * E.g.; for a list of recipes represented by (<i>primaryIdx</i>, <i>secondaryIdx</i>);
 * they will be sorted as such:<br>
 * (-1, 0); (0, 0); (1, 0); (2, 0); (3, -1); (3, 2); (4, 0); (6, -1); (7, 0); ...
 */
public class RecipeIndex implements Comparable<RecipeIndex> {

    private static Set<RecipeIndex> toReset = new ObjectOpenHashSet<>();
    private static Set<GTRecipeCategory> toSortCategories = new ObjectOpenHashSet<>();

    // Contains the recipe category. (Static)
    private final GTRecipeCategory category;

    // Contains the original index. (Static)
    // Used following grs reload to reset index.
    private final int originalIdx;

    // The main positioning variable. (Dynamic)
    private int primaryIdx;

    // Secondary positioning variable. (Dynamic)
    // Used so that scripts can infinitely stack recipes after/before recipes
    private int secondaryIdx;

    // Only to be used internally.
    // Creates a new recipe index at position 0.
    @GroovyBlacklist
    public RecipeIndex(GTRecipeCategory category) {
        this.originalIdx = 0;
        this.primaryIdx = 0;
        this.secondaryIdx = 0;
        this.category = category;
    }

    // Only to be used internally
    // Used when adding a new recipe. Sets this object to be after the provided one.
    @GroovyBlacklist
    public RecipeIndex(GTRecipeCategory category, Recipe recipe) {
        this.originalIdx = getRecipeIndex(recipe).originalIdx + 1;
        this.primaryIdx = this.originalIdx;
        this.secondaryIdx = 0;
        this.category = category;
    }

    // Only to be used internally.
    @GroovyBlacklist
    public void reset() {
        primaryIdx = originalIdx;
        secondaryIdx = 0;
    }

    public int getOriginalIdx() {
        return originalIdx;
    }

    public int getPrimaryIdx() {
        return primaryIdx;
    }

    public int getSecondaryIdx() {
        return secondaryIdx;
    }

    // General setter for use in grs if needed
    // Scripting Environment Use Only
    @SuppressWarnings("unused")
    public RecipeIndex setPrimaryIdx(int primaryIdx) {
        this.primaryIdx = primaryIdx;
        onChangedIdx();
        return this;
    }

    // General setter for use in grs if needed
    // Scripting Environment Use Only
    @SuppressWarnings("unused")
    public RecipeIndex setSecondaryIdx(int secondaryIdx) {
        this.secondaryIdx = secondaryIdx;
        onChangedIdx();
        return this;
    }

    // Sets the dynamic indices to place this recipe right before the provided one.
    // Scripting Environment Use Only
    public void rightBefore(Recipe recipe) {
        rightBefore(getRecipeIndex(recipe));
    }

    // Sets the dynamic indices to place this recipe right before the provided one.
    // Scripting Environment Use Only
    public void rightBefore(RecipeIndex other) {
        primaryIdx = other.primaryIdx;
        secondaryIdx = other.secondaryIdx - 1;
        onChangedIdx();
    }

    // Sets the dynamic indices to place this recipe right after the provided one.
    // Scripting Environment Use Only
    public void rightAfter(Recipe recipe) {
        rightAfter(getRecipeIndex(recipe));
    }

    // Sets the dynamic indices to place this recipe right after the provided one.
    // Scripting Environment Use Only
    public void rightAfter(RecipeIndex other) {
        primaryIdx = other.primaryIdx;
        secondaryIdx = other.secondaryIdx + 1;
        onChangedIdx();
    }

    public boolean changed() {
        return primaryIdx != originalIdx || secondaryIdx != 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof RecipeIndex that)) return false;
        return primaryIdx == that.primaryIdx && secondaryIdx == that.secondaryIdx && originalIdx == that.originalIdx;
    }

    @Override
    public int hashCode() {
        return Objects.hash(primaryIdx, secondaryIdx, originalIdx);
    }

    @Override
    public int compareTo(@NotNull RecipeIndex o) {
        if (primaryIdx == o.primaryIdx) {
            // If they are equal, compare using original idx
            // to ensure final order respects insertion order.
            if (secondaryIdx == o.secondaryIdx) {
                // Backup comparison
                return originalIdx - o.originalIdx;
            }

            // Secondary comparison
            return secondaryIdx - o.secondaryIdx;
        }
        // Primary comparison
        return primaryIdx - o.primaryIdx;
    }

    private void onChangedIdx() {
        // Do nothing if not on client
        if (!LabsSide.isClient()) return;

        // Do nothing if no change
        if (!changed()) return;

        toReset.add(this);
        toSortCategories.add(category);
    }

    @GroovyBlacklist
    public static void onScriptReload() {
        toReset.forEach(RecipeIndex::reset);
        toReset = new ObjectOpenHashSet<>();

        sortCategories();
        toSortCategories = new ObjectOpenHashSet<>();
    }

    @GroovyBlacklist
    public static void sortCategories() {
        NomiLabs.LOGGER.info("[RecipeIdx] Sorting {} GTRecipeCategory JEI views...", toSortCategories.size());
        toSortCategories.forEach(
                category -> category.getRecipeMap().getRecipesByCategory().get(category).sort(Comparator.comparing(
                        RecipeIndex::getRecipeIndex)));
    }

    /**
     * Gets the recipe index.
     *
     * @return The recipe index. Guaranteed to be non-null once the recipe has been added to a recipemap.
     */
    public static RecipeIndex getRecipeIndex(Recipe recipe) {
        return ((FlaggableIndexedRecipe) recipe).labs$getIdx();
    }
}
