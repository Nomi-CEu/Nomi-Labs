package com.nomiceu.nomilabs.mixin.ae2;

import java.io.IOException;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.inventory.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.nomiceu.nomilabs.integration.ae2.MaxCraftContainer;
import com.nomiceu.nomilabs.util.LabsTranslate;

import appeng.client.gui.AEBaseGui;
import appeng.client.gui.implementations.GuiCraftAmount;
import appeng.core.AELog;
import appeng.core.sync.network.NetworkHandler;
import appeng.core.sync.packets.PacketCraftRequest;
import appeng.core.sync.packets.PacketValueConfig;

/**
 * Adds Max Craft, which replaces the Next button while Alt is held. Holding Shift as well crafts it straight away.
 * <p>
 * Skips addon GUIs which extend this, as they handle their own craft requests.
 */
@Mixin(value = GuiCraftAmount.class, remap = false)
public abstract class GuiCraftAmountMixin extends AEBaseGui {

    @Shadow
    private GuiTextField amountToCraft;

    @Shadow
    private GuiButton next;

    @Unique
    private boolean labs$searching = false;

    @Unique
    private boolean labs$startAfterSearch = false;

    @Unique
    private long labs$lastMaxCraftId = 0L;

    /**
     * Mandatory Ignored Constructor
     */
    private GuiCraftAmountMixin(Container container) {
        super(container);
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true, remap = true)
    private void handleMaxCraft(GuiButton btn, CallbackInfo ci) {
        if (!labs$isAe2Gui() || btn != next) return;

        if (labs$searching) {
            ci.cancel();
            return;
        }

        if (!isAltKeyDown()) return;
        ci.cancel();

        labs$searching = true;
        labs$startAfterSearch = isShiftKeyDown();
        try {
            NetworkHandler.instance().sendToServer(new PacketValueConfig(MaxCraftContainer.ACTION, ""));
        } catch (IOException e) {
            AELog.error(e);
            labs$searching = false;
        }
    }

    @Inject(method = "drawBG", at = @At("HEAD"))
    private void receiveMaxCraft(int offsetX, int offsetY, int mouseX, int mouseY, CallbackInfo ci) {
        if (!labs$isAe2Gui()) return;

        var container = (MaxCraftContainer) inventorySlots;
        if (container.labs$getMaxCraftId() == labs$lastMaxCraftId) return;

        labs$lastMaxCraftId = container.labs$getMaxCraftId();
        labs$searching = false;

        long max = container.labs$getMaxCraftResult();
        amountToCraft.setText(Long.toString(max));

        if (labs$startAfterSearch && max > 0)
            NetworkHandler.instance().sendToServer(new PacketCraftRequest((int) max, true));
    }

    @Inject(method = "drawBG", at = @At("RETURN"))
    private void displayMaxButton(int offsetX, int offsetY, int mouseX, int mouseY, CallbackInfo ci) {
        if (!labs$isAe2Gui()) return;

        if (labs$searching) {
            next.displayString = LabsTranslate.translate("gui.appliedenergistics2.max_craft.searching");
            next.enabled = false;
        } else if (isAltKeyDown()) {
            next.displayString = LabsTranslate.translate(isShiftKeyDown() ? "gui.appliedenergistics2.max_craft.start" :
                    "gui.appliedenergistics2.max_craft");
            next.enabled = true;
        }
    }

    @Unique
    private boolean labs$isAe2Gui() {
        return ((Object) this).getClass() == GuiCraftAmount.class;
    }
}
