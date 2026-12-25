package com.nomiceu.nomilabs.gregtech.recipe;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RecipeSearchUtil {

    @NotNull
    public static <T> List<T> validateList(@Nullable List<T> list) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        return list;
    }

    @NotNull
    public static List<ItemStack> removeEmptyStacks(List<ItemStack> inputs) {
        return inputs.stream().filter((s) -> !s.isEmpty()).collect(Collectors.toList());
    }

    @NotNull
    public static List<FluidStack> removeEmptyFluids(List<FluidStack> fluidInputs) {
        return fluidInputs.stream().filter((f) -> f != null && f.amount != 0).collect(Collectors.toList());
    }
}
