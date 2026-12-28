package com.nomiceu.nomilabs.mixin.gregtech;

import com.nomiceu.nomilabs.gregtech.mixinhelper.WidgetCloseButton;
import gregtech.api.gui.Widget;
import net.minecraft.inventory.IInventory;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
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

@Mixin(value = GhostCircuitSlotWidget.class, remap = false)
public class GhostCircuitSlotWidgetMixin extends SlotWidget {

    private static final int LABS$POPUP_WIDTH = 18 * 4 + 20;
    private static final int LABS$POPUP_HEIGHT = 18 * 8 + 20;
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

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void openPopup(int mouseX, int mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (isMouseOverElement(mouseX, mouseY) && gui != null) {
            if (button == 0 && TooltipHelper.isShiftDown()) {
                labs$showGui = true;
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
            builder.widget(new WidgetCloseButton(LABS$POPUP_WIDTH - 9, 1, 8, 8));
            //builder.widget(new LabelWidget(LABS$POPUP_WIDTH / 2, 5, "nomilabs.gui.mte.circuit").setXCentered(true));
            //builder.widget(new CircuitAppearanceSlot(LABS$POPUP_WIDTH / 2 - LABS$SLOT_SIZE / 2, 19, LABS$SLOT_SIZE,
             //       LABS$SLOT_SIZE, 15));
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 4; j++) {
                    int index = i * 4 + j + 1; // Skip empty circ; can be set via shift-right-click
                    builder.widget(new WidgetCircuitAppearanceSlot(10 + 18 * j, 10 + 18 * i, LABS$SLOT_SIZE,
                                                                   LABS$SLOT_SIZE, index));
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
