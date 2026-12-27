package com.nomiceu.nomilabs.gregtech.mixinhelper;

import java.util.function.Consumer;

import com.nomiceu.nomilabs.gregtech.jei.RecipeIndex;

public interface AccessibleRecipeBuilder<R> {

    Consumer<R> labs$getOnBuildAction();

    void labs$invalidateOnBuildAction();

    void labs$setIdxTransformer(Consumer<RecipeIndex> idxTransformer);
}
