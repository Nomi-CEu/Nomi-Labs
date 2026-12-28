package com.nomiceu.nomilabs.mixin.gregtech;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.nomiceu.nomilabs.gregtech.mixinhelper.AccessibleModularUIGui;

import gregtech.api.gui.impl.ModularUIGui;

/**
 * Allows the circuit selector to be not overlapping JEI.
 */
@Mixin(value = ModularUIGui.class, remap = false)
public class ModularUIGuiMixin implements AccessibleModularUIGui {

    @Unique
    @Nullable
    private ModularUIGui labs$extraPanel;

    @Unique
    @Override
    public void labs$setExtraPanel(ModularUIGui extraPanel) {
        this.labs$extraPanel = extraPanel;
    }

    @Unique
    @Override
    public @Nullable ModularUIGui labs$getExtraPanel() {
        return labs$extraPanel;
    }
}
