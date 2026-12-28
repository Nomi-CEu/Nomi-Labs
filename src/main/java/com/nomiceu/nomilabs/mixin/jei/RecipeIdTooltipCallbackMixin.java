package com.nomiceu.nomilabs.mixin.jei;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.nomiceu.nomilabs.config.LabsConfig;
import com.nomiceu.nomilabs.integration.jei.LabsJEIPlugin;
import com.nomiceu.nomilabs.util.LabsSide;

import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.config.Config;
import mezz.jei.gui.ingredients.RecipeIdTooltipCallback;

/**
 * Allows adding Custom Recipe Input and Output Tooltips, and adds a new line before any recipe output tooltip
 * (including `Recipe By <modid>`)
 */
@Mixin(value = RecipeIdTooltipCallback.class, remap = false)
public class RecipeIdTooltipCallbackMixin<T> {

    @Shadow
    @Final
    private ResourceLocation recipeId;

    @Shadow
    @Final
    private IIngredientHelper<T> ingredientHelper;

    @Shadow
    @Final
    private boolean includeRecipeBy;

    @Inject(method = "onTooltip", at = @At("HEAD"))
    private void addRecipeIngredientTooltips(int slotIndex, boolean input, T ingredient, List<String> tooltip,
                                             CallbackInfo ci) {
        if (LabsSide.isServer()) return;

        if (input) {
            int index = slotIndex - 1;
            if (index < 0 || index > 8) return;

            var inputTooltip = LabsJEIPlugin.getRecipeInputTooltip(recipeId, index);
            if (LabsConfig.modIntegration.addJEIIngEmptyLine && !inputTooltip.isEmpty())
                tooltip.add("");
            tooltip.addAll(inputTooltip);
            return;
        }

        String recipeModId = recipeId.getNamespace();
        String ingredientModId = ingredientHelper.getDisplayModId(ingredient);

        boolean modIdDifferent = !ingredientModId.isEmpty() && !recipeModId.equals(ingredientModId);
        boolean showRecipeBy = includeRecipeBy && Config.getTooltipShowRecipeBy() && modIdDifferent;

        boolean showAdvanced = Minecraft.getMinecraft().gameSettings.advancedItemTooltips || GuiScreen.isShiftKeyDown();

        var outputTooltip = LabsJEIPlugin.getRecipeOutputTooltip(recipeId);
        if (LabsConfig.modIntegration.addJEIIngEmptyLine &&
                (showRecipeBy || showAdvanced || !outputTooltip.isEmpty()))
            tooltip.add("");
        tooltip.addAll(outputTooltip);
    }
}
