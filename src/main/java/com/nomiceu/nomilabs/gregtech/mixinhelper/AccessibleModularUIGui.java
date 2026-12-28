package com.nomiceu.nomilabs.gregtech.mixinhelper;

import org.jetbrains.annotations.Nullable;

import gregtech.api.gui.impl.ModularUIGui;

public interface AccessibleModularUIGui {

    void labs$setExtraPanel(ModularUIGui extraPanel);

    @Nullable
    ModularUIGui labs$getExtraPanel();
}
