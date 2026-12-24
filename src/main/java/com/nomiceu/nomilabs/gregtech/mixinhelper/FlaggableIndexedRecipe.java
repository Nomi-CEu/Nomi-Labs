package com.nomiceu.nomilabs.gregtech.mixinhelper;

import org.jetbrains.annotations.Nullable;

import com.cleanroommc.groovyscript.api.GroovyBlacklist;
import com.nomiceu.nomilabs.gregtech.jei.RecipeIndex;

public interface FlaggableIndexedRecipe {

    void labs$setFlag(String flag);

    @Nullable
    String labs$getFlag();

    /**
     * Not to be used by scripting.
     * Intended to be used ONLY ONCE for INIT ONLY.
     */
    @GroovyBlacklist
    void labs$setIdx(RecipeIndex idx);

    /**
     * Gets the recipe index.
     * Can be called directly by grs; but would be used in advanced cases only.
     * Thus follows mixin naming pattern.
     * 
     * @return The recipe index. Guaranteed to be non-null once the recipe has been added to a recipemap.
     */
    RecipeIndex labs$getIdx();
}
