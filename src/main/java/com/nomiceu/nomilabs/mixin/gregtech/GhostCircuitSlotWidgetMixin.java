package com.nomiceu.nomilabs.mixin.gregtech;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.nomiceu.nomilabs.gregtech.mixinhelper.WidgetCloseButton;
import com.nomiceu.nomilabs.util.LabsTranslate;
import gregtech.api.gui.widgets.LabelWidget;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.nomiceu.nomilabs.gregtech.mixinhelper.WidgetCircuitAppearanceSlot;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.impl.ModularUIGui;
import gregtech.api.gui.widgets.GhostCircuitSlotWidget;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.util.Position;
import gregtech.client.utils.TooltipHelper;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = GhostCircuitSlotWidget.class, remap = false)
public class GhostCircuitSlotWidgetMixin extends SlotWidget {

    @Shadow
    @Final
    private static int SET_TO_N;
    private static final int LABS$POPUP_WIDTH = 18 * 4 + 14;
    private static final int LABS$POPUP_HEIGHT = 18 * 8 + 24;
    private static final int LABS$SLOT_SIZE = 18;
    boolean labs$showGui = false;
    ModularUIGui labs$gui;

    private GhostCircuitSlotWidgetMixin(IInventory inventory, int slotIndex, int xPosition, int yPosition,
                                        boolean canTakeItems, boolean canPutItems) {
        super(inventory, slotIndex, xPosition, yPosition, canTakeItems, canPutItems);
    }

    @Inject(method = "drawInForeground", at = @At("HEAD"))
    private void drawOverlap(int mouseX, int mouseY, CallbackInfo ci) {
        if (labs$showGui)
            labs$getLabsPopup().drawScreen(mouseX, mouseY, 0);
    }

    @Override
    public boolean keyTyped(char charTyped, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE && labs$showGui) {
            labs$showGui = false;
            return true;
        }
        return false;
    }

    @WrapOperation(method = "drawInForeground", at = @At(value = "INVOKE", target = "Lgregtech/api/gui/widgets/GhostCircuitSlotWidget;drawHoveringText(Lnet/minecraft/item/ItemStack;Ljava/util/List;III)V"))
    private void addCustomTooltip(GhostCircuitSlotWidget instance, ItemStack itemStack, List<String> list, int i, int j, int k,
                                  Operation<Void> original) {
        String extraTooltip;
        if (labs$showGui)
            extraTooltip = LabsTranslate.translate("nomilabs.gui.circuit_config.close");
        else
            extraTooltip = LabsTranslate.translate("nomilabs.gui.circuit_config.open");

        // Insert right before shift-right-click details (aka second-last)
        // Copy into a list where we can change the size
        List<String> tooltip = new ArrayList<>(list);
        tooltip.add(tooltip.size() - 1, extraTooltip);

        original.call(instance, itemStack, tooltip, i, j, k);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void openPopup(int mouseX, int mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (isMouseOverElement(mouseX, mouseY) && gui != null) {
            if (button == 0 && TooltipHelper.isShiftDown()) {
                labs$showGui = !labs$showGui;
                return;
            }
        }

        if (labs$showGui && labs$gui != null) {
            for (var widget : labs$gui.getModularUI().guiWidgets.values()) {
                if (widget.mouseClicked(mouseX, mouseY, button)) {
                    cir.setReturnValue(true);
                    if (consumer != null) consumer.accept(this);
                    return;
                }
            }
        }
    }

    @Override
    public void setParentPosition(Position parentPosition) {
        super.setParentPosition(parentPosition);
        if (labs$showGui && labs$gui != null)
            labs$gui.initGui();
    }

    @Unique
    private ModularUIGui labs$getLabsPopup() {
        if (labs$gui == null) {
            var builder = ModularUI.builder(GuiTextures.BACKGROUND, LABS$POPUP_WIDTH, LABS$POPUP_HEIGHT);
            builder.widget(new WidgetCloseButton(LABS$POPUP_WIDTH - 14, 5, 9, 9, () -> labs$showGui = false));
            builder.widget(new LabelWidget(5, 5, "nomilabs.gui.mte.circuit"));
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 4; j++) {
                    int index = i * 4 + j + 1; // Skip empty circ; can be set via shift-right-click
                    builder.widget(new WidgetCircuitAppearanceSlot(7 + 18 * j, 17 + 18 * i, LABS$SLOT_SIZE,
                                                                   LABS$SLOT_SIZE, index, () -> writeClientAction(SET_TO_N, buf -> buf.writeVarInt(index))));
                }
            }
            var modularUI = builder.build(gui.holder, gui.entityPlayer);
            labs$gui = new ModularUIGui(modularUI) {

                @Override
                public void initGui() {
                    guiLeft = getGuiLeft();
                    guiTop = getGuiTop();
                    xSize = modularUI.getWidth();
                    ySize = modularUI.getHeight();
                    modularUI.initWidgets();
                    modularUI.guiWidgets.values()
                            .forEach(widget -> widget.setParentPosition(new Position(getGuiLeft(), getGuiTop())));
                }

                @Override
                public int getGuiLeft() {
                    return guiLeft = gui.getGuiLeft() + gui.getWidth();
                }

                @Override
                public int getGuiTop() {
                    return guiTop = gui.getGuiTop();
                }

                @Override
                public void drawScreen(int mouseX, int mouseY, float partialTicks) {
                    drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
                    drawGuiContainerForegroundLayer(mouseX, mouseY);
                }
            };
        }
        labs$gui.initGui();
        return labs$gui;
    }
}
