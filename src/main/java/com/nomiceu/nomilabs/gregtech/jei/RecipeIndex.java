package com.nomiceu.nomilabs.gregtech.jei;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.groovyscript.api.GroovyBlacklist;
import com.cleanroommc.groovyscript.api.GroovyLog;
import com.nomiceu.nomilabs.NomiLabs;
import com.nomiceu.nomilabs.gregtech.mixinhelper.AccessibleRecipeMap;
import com.nomiceu.nomilabs.gregtech.mixinhelper.FlaggableIndexedRecipe;
import com.nomiceu.nomilabs.gregtech.recipe.RecipeSearchUtil;
import com.nomiceu.nomilabs.util.LabsGroovyHelper;
import com.nomiceu.nomilabs.util.LabsSide;

import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeMap;
import gregtech.api.recipes.category.GTRecipeCategory;
import gregtech.api.recipes.chance.output.impl.ChancedFluidOutput;
import gregtech.api.recipes.chance.output.impl.ChancedItemOutput;
import gregtech.integration.groovy.VirtualizedRecipeMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

/**
 * A definition for the index of this recipe in JEI for its recipe category.
 * <p>
 * Recipes are sorted, <i>stably</i>, according to primary and secondary indices.<br>
 * E.g.; for a list of recipes represented by (<i>primaryIdx</i>, <i>secondaryIdx</i>);
 * they will be sorted as such:<br>
 * (-1, 0); (0, 0); (1, 0); (2, 0); (3, -1); (3, 2); (4, 0); (6, -1); (7, 0); ...
 */
public class RecipeIndex implements Comparable<RecipeIndex> {

    private static final int FIRST_INDEX = -1;
    private static final int LAST_INDEX = Integer.MAX_VALUE;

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

    // Only to be used by immutable constructor.
    // Creates a copy
    private RecipeIndex(RecipeIndex toCopy) {
        this.originalIdx = toCopy.originalIdx;
        this.primaryIdx = toCopy.primaryIdx;
        this.secondaryIdx = toCopy.secondaryIdx;
        this.category = toCopy.category;
    }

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

    /**
     * ALL modifications to recipeidx's primary and secondary indices (apart from resets)
     * MUST go through here.
     */
    public RecipeIndex setIdx(int primaryIdx, int secondaryIdx) {
        // Do nothing if not on client
        if (!LabsSide.isClient()) return this;

        this.primaryIdx = primaryIdx;
        this.secondaryIdx = secondaryIdx;

        // Don't add to reset and sort if no change
        if (!changed()) return this;

        toReset.add(this);
        toSortCategories.add(category);
        return this;
    }

    /**
     * Changes only the primary index.
     * Scripting environment use ONLY.
     */
    @SuppressWarnings("unused")
    public RecipeIndex setPrimaryIdx(int primaryIdx) {
        return setIdx(primaryIdx, secondaryIdx);
    }

    /**
     * Changes only the secondary index.
     * Scripting environment use ONLY.
     */
    @SuppressWarnings("unused")
    public RecipeIndex setSecondaryIdx(int secondaryIdx) {
        return setIdx(primaryIdx, secondaryIdx);
    }

    /**
     * Sets the dynamic indices to be the same as the provided index. Scripting environment use ONLY.
     *
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    @SuppressWarnings("unused")
    public RecipeIndex to(RecipeIndex idx) {
        return setIdx(idx.primaryIdx, idx.secondaryIdx);
    }

    /**
     * Sets the dynamic indices to be 'first' in the category. Scripting environment use ONLY.
     * 
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toFirst() {
        return setIdx(FIRST_INDEX, 0);
    }

    /**
     * Sets the dynamic indices to be 'first' in the category. Scripting environment use ONLY.
     * 
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toLast() {
        return setIdx(LAST_INDEX, 0);
    }

    /**
     * Sets the dynamic indices to place this recipe right before the provided one. Scripting environment use ONLY.
     * 
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toBefore(Recipe recipe) {
        return toBefore(getRecipeIndex(recipe));
    }

    /**
     * Sets the dynamic indices to place this recipe right before the provided one. Scripting environment use ONLY.
     * 
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    public RecipeIndex toBefore(RecipeIndex other) {
        return setIdx(other.primaryIdx, other.secondaryIdx - 1);
    }

    /**
     * Sets the dynamic indices to place this recipe right after the provided one. Scripting environment use ONLY.
     * 
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toAfter(Recipe recipe) {
        return toAfter(getRecipeIndex(recipe));
    }

    /**
     * Sets the dynamic indices to place this recipe right after the provided one. Scripting environment use ONLY.
     * 
     * @implNote Insertion order is respected; if a index in the same category called this before, they will be before
     *           this one.
     */
    public RecipeIndex toAfter(RecipeIndex other) {
        return setIdx(other.primaryIdx, other.secondaryIdx + 1);
    }

    /**
     * Increases the secondary index by 1.
     * Scripting environment use ONLY.
     */
    @SuppressWarnings("unused")
    public RecipeIndex increment() {
        return increment(1);
    }

    /**
     * Increases the secondary index by the amount specified.
     * Scripting environment use ONLY.
     */
    public RecipeIndex increment(int amt) {
        return setIdx(primaryIdx, secondaryIdx + amt);
    }

    /**
     * Decreases the secondary index by 1.
     * Scripting environment use ONLY.
     */
    @SuppressWarnings("unused")
    public RecipeIndex decrement() {
        return decrement(1);
    }

    /**
     * Decreases the secondary index by the amount specified.
     * Scripting environment use ONLY.
     */
    public RecipeIndex decrement(int amt) {
        return setIdx(primaryIdx, secondaryIdx - amt);
    }

    /**
     * Sets the secondary index to its minimum value.
     * Scripting environment use ONLY.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toMinSecondary() {
        return setIdx(primaryIdx, Integer.MIN_VALUE);
    }

    /**
     * Sets the secondary index to its maximum value.
     * Scripting environment use ONLY.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toMaxSecondary() {
        return setIdx(primaryIdx, Integer.MAX_VALUE);
    }


    /**
     * Sets this recipe's index to immediately before the lowest-index recipe found with the provided outputs; in the
     * category of this recipe index.
     * Scripting environment use ONLY.
     *
     * @implNote Since each call of this does a re-search; in the case a new recipe creates a new recipe with the same
     *           outputs;
     *           * that recipe will be accounted for in lowest-index.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toFirstByOutput(List<ItemStack> items,
                                       List<FluidStack> fluids, List<ChancedItemOutput> chancedItems,
                                       List<ChancedFluidOutput> chancedFluids) {
        var indices = findRecipeIndicesByOutput(category, items, fluids, chancedItems, chancedFluids);
        if (indices.isEmpty()) return this;

        return toBefore(indices.get(0));
    }

    /**
     * Sets this recipe's index immediately before the lowest-index recipe found with the provided outputs; in the
     * category of this recipe index.
     * Scripting environment use ONLY.
     *
     * @implNote Since each call of this does a re-search; in the case a new recipe creates a new recipe with the same
     *           outputs;
     *           * that recipe will be accounted for in lowest-index.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toFirstByOutput(List<ItemStack> items,
                                       List<FluidStack> fluids) {
        return toFirstByOutput(items, fluids, null, null);
    }

    /**
     * Sets this recipe's index immediately before the lowest-index recipe with the same outputs as the provided recipe;
     * in the category of this recipe index.
     * Scripting environment use ONLY.
     *
     * @implNote Since each call of this does a re-search; in the case a new recipe creates a new recipe with the same
     *           outputs;
     *           that recipe will be accounted for in lowest-index.
     * @param recipe The recipe providing recipemap, category, and outputs for search.
     */
    @SuppressWarnings("unused")
    public RecipeIndex toFirstByOutput(Recipe recipe) {
        return toFirstByOutput(recipe.getOutputs(), recipe.getFluidOutputs(),
                               recipe.getChancedOutputs().getChancedEntries(), recipe.getChancedFluidOutputs().getChancedEntries());
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the provided outputs and category.
     * Scripting environment use ONLY.
     *
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    public static List<RecipeIndex> findRecipeIndicesByOutput(GTRecipeCategory category,
                                                              List<ItemStack> items,
                                                              List<FluidStack> fluids,
                                                              List<ChancedItemOutput> chancedItems,
                                                              List<ChancedFluidOutput> chancedFluids) {
        items = RecipeSearchUtil.removeEmptyStacks(RecipeSearchUtil.validateList(items));
        fluids = RecipeSearchUtil.removeEmptyFluids(RecipeSearchUtil.validateList(fluids));
        chancedItems = RecipeSearchUtil.validateList(chancedItems);
        chancedFluids = RecipeSearchUtil.validateList(chancedFluids);

        var foundRecipes = ((AccessibleRecipeMap) category.getRecipeMap()).findByOutput(items, fluids, chancedItems,
                chancedFluids,
                recipe -> Objects.equals(category, recipe.getRecipeCategory()));

        if (foundRecipes == null || foundRecipes.isEmpty()) {
            if (LabsGroovyHelper.isRunningGroovyScripts()) {
                GroovyLog
                        .msg("Error finding GregTech " + category.getRecipeMap().unlocalizedName +
                                " recipe indices by output")
                        .add("could not find recipe for: category: " + category + ", items: " + items + ", fluids: " +
                                fluids + ", chanced items: " + chancedItems + ", chanced fluids: " + chancedFluids)
                        .error()
                        .post();
            }
            return Collections.emptyList();
        }

        List<RecipeIndex> indices = new ArrayList<>(foundRecipes.size());
        for (var recipe : foundRecipes) {
            indices.add(getRecipeIndex(recipe));
        }
        indices.sort(Comparator.naturalOrder());
        return indices;
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the provided outputs and the provided category.
     * Scripting environment use ONLY.
     *
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    @SuppressWarnings("unused")
    public static List<RecipeIndex> findRecipeIndicesByOutput(GTRecipeCategory category, List<ItemStack> items,
                                                              List<FluidStack> fluids) {
        return findRecipeIndicesByOutput(category, items, fluids, null, null);
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the provided outputs and the default category of the
     * recipe map.
     * Scripting environment use ONLY.
     *
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    @SuppressWarnings("unused")
    public static List<RecipeIndex> findRecipeIndicesByOutput(RecipeMap<?> map,
                                                              List<ItemStack> items,
                                                              List<FluidStack> fluids,
                                                              List<ChancedItemOutput> chancedItems,
                                                              List<ChancedFluidOutput> chancedFluids) {
        var category = GTRecipeCategory.getByName(map.unlocalizedName);
        if (category == null) {
            GroovyLog
                    .msg("Error finding recipe indices by output for map " + map.unlocalizedName +
                            " as the standard category does not exist for this recipe map.")
                    .add("Please use the version with a direct category specification.")
                    .error()
                    .post();
            return Collections.emptyList();
        }
        return findRecipeIndicesByOutput(category, items, fluids, chancedItems, chancedFluids);
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the provided outputs and the default category of the
     * recipe map.
     * Scripting environment use ONLY.
     *
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    @SuppressWarnings("unused")
    public static List<RecipeIndex> findRecipeIndicesByOutput(RecipeMap<?> map, List<ItemStack> items,
                                                              List<FluidStack> fluids) {
        return findRecipeIndicesByOutput(map, items, fluids, null, null);
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the provided outputs and the default category of the
     * recipe map.
     * Scripting environment use ONLY.
     *
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    @SuppressWarnings("unused")
    public static List<RecipeIndex> findRecipeIndicesByOutput(VirtualizedRecipeMap map, List<ItemStack> items,
                                                              List<FluidStack> fluids,
                                                              List<ChancedItemOutput> chancedItems,
                                                              List<ChancedFluidOutput> chancedFluids) {
        return findRecipeIndicesByOutput(map.getRecipeMap(), items, fluids, null, null);
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the provided outputs and the default category of the
     * recipe map.
     * Scripting environment use ONLY.
     *
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    @SuppressWarnings("unused")
    public static List<RecipeIndex> findRecipeIndicesByOutput(VirtualizedRecipeMap map, List<ItemStack> items,
                                                              List<FluidStack> fluids) {
        return findRecipeIndicesByOutput(map, items, fluids, null, null);
    }

    /**
     * Retrieves a sorted list of recipe indices for recipes with the same outputs and category as the provided recipe.
     * Scripting environment use ONLY.
     *
     * @param recipe The recipe providing recipemap, category, and outputs for search.
     * @return The matching recipe indices, sorted in JEI order, or an empty list (with error) if no recipes were found.
     */
    @SuppressWarnings("unused")
    public static List<RecipeIndex> findRecipeIndicesByOutput(Recipe recipe) {
        return findRecipeIndicesByOutput(recipe.getRecipeCategory(), recipe.getOutputs(),
                recipe.getFluidOutputs(), recipe.getChancedOutputs().getChancedEntries(),
                recipe.getChancedFluidOutputs().getChancedEntries());
    }

    public boolean changed() {
        return primaryIdx != originalIdx || secondaryIdx != 0;
    }

    /**
     * Creates an immutable view of this recipe index.
     */
    public Immutable toImmutable() {
        return new Immutable(this);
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

    @GroovyBlacklist
    public static void onScriptReload() {
        NomiLabs.LOGGER.info("[GT-JEI RecipeIdx] Resetting {} recipe indices...", toReset.size());
        toReset.forEach(RecipeIndex::reset);
        toReset = new ObjectOpenHashSet<>();

        sortCategories();
        toSortCategories = new ObjectOpenHashSet<>();
    }

    @GroovyBlacklist
    public static void sortCategories() {
        NomiLabs.LOGGER.info("[GT-JEI RecipeIdx] Sorting {} recipe categories...", toSortCategories.size());
        var time = System.currentTimeMillis();
        toSortCategories.forEach(
                category -> {
                    NomiLabs.LOGGER.debug("[GT-JEI RecipeIdx] Sorting category {}", category.getName());
                    category.getRecipeMap().getRecipesByCategory().get(category).sort(Comparator.comparing(
                            RecipeIndex::getRecipeIndex));
                });
        NomiLabs.LOGGER.info("[RecipeIdx] Sorting recipe categories took {} ms.", System.currentTimeMillis() - time);
    }

    /**
     * Gets the recipe index.
     *
     * @return The recipe index. Guaranteed to be non-null once the recipe has been added to a recipemap.
     */
    public static RecipeIndex getRecipeIndex(Recipe recipe) {
        return ((FlaggableIndexedRecipe) recipe).labs$getIdx();
    }

    public static class Immutable extends RecipeIndex {

        public Immutable(RecipeIndex index) {
            super(index);
        }

        @Override
        public RecipeIndex setIdx(int primaryIdx, int secondaryIdx) {
            throw new UnsupportedOperationException("Immutable Recipe Index cannot be modified");
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Immutable && super.equals(o);
        }
    }
}
