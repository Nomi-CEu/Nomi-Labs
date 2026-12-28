package com.nomiceu.nomilabs.mixin.gregtech;

import java.awt.*;
import java.util.Collection;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.nomiceu.nomilabs.gregtech.mixinhelper.AccessibleModularUIGui;

import gregtech.api.gui.impl.ModularUIGui;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;

/**
 * Allows adding jei exclusion areas in widgets.
 */
@Mixin(value = ModularUIGui.class, remap = false)
public class ModularUIGuiMixin implements AccessibleModularUIGui {

    /**
     * By defining this structure as a map; its easy to update the area upon gui changes, etc.
     */
    @Unique
    private final Map<String, Rectangle> labs$extraAreas = new Object2ObjectLinkedOpenHashMap<>();

    @Override
    public void labs$removeExtraArea(String id) {
        labs$extraAreas.remove(id);
    }

    @Unique
    @Override
    public void labs$addExtraArea(String id, Rectangle area) {
        labs$extraAreas.put(id, area);
    }

    @Unique
    @Override
    public Collection<Rectangle> labs$getExtraAreas() {
        return labs$extraAreas.values();
    }
}
