package com.nomiceu.nomilabs.mixin.jei;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.nomiceu.nomilabs.integration.jei.mixinhelper.NonUnwrappedHandlers;

import mezz.jei.api.gui.IGhostIngredientHandler;
import mezz.jei.bookmarks.BookmarkItem;
import mezz.jei.gui.ghost.GhostIngredientDragManager;
import mezz.jei.input.IClickedIngredient;

/**
 * Allows us to specify handlers for which to not unwrap the BookmarkItem,
 * such that we can preserve the amount.
 * Note that only the actual drag use bookmark item.
 * The highlighting is still done with normal ItemStacks due to the complex mixins required for it to use bookmark
 * items.
 */
@Mixin(value = GhostIngredientDragManager.class, remap = false)
public class GhostIngredientDragManagerMixin {

    /**
     * Makes actual ghost dragging use unwrapped bookmarkitems.
     */
    @WrapMethod(method = "startGhostIngredientDrag")
    private <T extends GuiScreen, V> boolean draggingUseBookmark(IGhostIngredientHandler<T> handler, T currentScreen,
                                                                 IClickedIngredient<?> clicked,
                                                                 V ingredient, Object bookmarkIngredient,
                                                                 boolean includeBookmarkTargets, int mouseButton,
                                                                 Operation<Boolean> original) {
        if (clicked.getValue() instanceof BookmarkItem<?> bookmarkItem &&
                NonUnwrappedHandlers.getNonUnwrappedHandlers().contains(handler.getClass()))
            return original.call(handler, currentScreen, clicked, bookmarkItem, bookmarkIngredient,
                    includeBookmarkTargets, mouseButton);

        return original.call(handler, currentScreen, clicked, ingredient, bookmarkIngredient, includeBookmarkTargets,
                mouseButton);
    }
}
