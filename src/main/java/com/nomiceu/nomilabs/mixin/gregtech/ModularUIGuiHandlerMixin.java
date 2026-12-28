package com.nomiceu.nomilabs.mixin.gregtech;

import static mezz.jei.api.gui.IGhostIngredientHandler.Target;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.nomiceu.nomilabs.gregtech.mixinhelper.AccessibleModularUIGui;
import com.nomiceu.nomilabs.integration.jei.BookmarkItemTargetWrapper;

import gregtech.api.gui.impl.ModularUIGui;
import gregtech.integration.jei.utils.ModularUIGuiHandler;
import mezz.jei.bookmarks.BookmarkItem;

/**
 * Fixes ghost ingredient drag from bookmarks.
 * Allows the circuit selector to be not overlapping JEI.
 */
@Mixin(value = ModularUIGuiHandler.class, remap = false)
public class ModularUIGuiHandlerMixin {

    @WrapMethod(method = "getTargets(Lgregtech/api/gui/impl/ModularUIGui;Ljava/lang/Object;Z)Ljava/util/List;")
    private <I> @NotNull List<Target<I>> normalizeBookmarkItems(ModularUIGui gui,
                                                                @NotNull I ingredient,
                                                                boolean doStart,
                                                                Operation<List<Target<?>>> original) {
        if (!(ingredient instanceof BookmarkItem<?> item))
            // noinspection unchecked
            return (List<Target<I>>) (Object) original.call(gui, ingredient, doStart);

        return BookmarkItemTargetWrapper.wrapOriginalTargets(
                original.call(gui, BookmarkItemTargetWrapper.getIngredientWithCount(item), doStart));
    }

    @WrapMethod(method = "getGuiExtraAreas(Lgregtech/api/gui/impl/ModularUIGui;)Ljava/util/List;")
    private @Nullable List<Rectangle> addExtraPanel(@NotNull ModularUIGui gui, Operation<List<Rectangle>> original) {
        var extraPanel = ((AccessibleModularUIGui) gui).labs$getExtraPanel();
        if (extraPanel == null) {
            // noinspection MixinExtrasOperationParameters
            return original.call(gui);
        }

        // Compatability with other mixins
        // noinspection MixinExtrasOperationParameters
        List<Rectangle> areas = new ArrayList<>(original.call(gui));
        areas.add(new Rectangle(extraPanel.getGuiLeft(), extraPanel.getGuiTop(), extraPanel.xSize, extraPanel.ySize));
        return areas;
    }
}
