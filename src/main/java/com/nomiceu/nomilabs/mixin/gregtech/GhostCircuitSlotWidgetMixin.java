package com.nomiceu.nomilabs.mixin.gregtech;

import java.util.ArrayList;
import java.util.List;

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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.nomiceu.nomilabs.gregtech.mixinhelper.AccessibleModularUIGui;
import com.nomiceu.nomilabs.gregtech.mixinhelper.WidgetCircuitAppearanceSlot;
import com.nomiceu.nomilabs.gregtech.mixinhelper.WidgetCloseButton;
import com.nomiceu.nomilabs.util.LabsTranslate;

import gregtech.api.capability.impl.GhostCircuitItemStackHandler;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.ModularUI;
import gregtech.api.gui.impl.ModularUIGui;
import gregtech.api.gui.widgets.GhostCircuitSlotWidget;
import gregtech.api.gui.widgets.LabelWidget;
import gregtech.api.gui.widgets.SlotWidget;
import gregtech.api.util.Position;
import gregtech.client.utils.TooltipHelper;

/**
 * Part of the implementation for the circuit selector.
 */
@Mixin(value = GhostCircuitSlotWidget.class, remap = false)
public class GhostCircuitSlotWidgetMixin extends SlotWidget {

    @Shadow
    @Final
    private static int SET_TO_N;

    @Shadow
    @Final
    private GhostCircuitItemStackHandler circuitInventory;

    @Unique
    private static final int LABS$POPUP_WIDTH = 18 * 4 + 14;

    @Unique
    private static final int LABS$POPUP_HEIGHT = 18 * 8 + 24;

    @Unique
    private static final int LABS$CLOSE_SIZE = 9;

    @Unique
    private static final int LABS$SLOT_SIZE = 18;

    @Unique
    boolean labs$showingGui = false;

    @Unique
    ModularUIGui labs$gui;

    private GhostCircuitSlotWidgetMixin(IInventory inventory, int slotIndex, int xPosition, int yPosition,
                                        boolean canTakeItems, boolean canPutItems) {
        super(inventory, slotIndex, xPosition, yPosition, canTakeItems, canPutItems);
    }

    @Inject(method = "drawInForeground", at = @At("HEAD"))
    private void drawOverlap(int mouseX, int mouseY, CallbackInfo ci) {
        if (labs$showingGui)
            labs$gui.drawScreen(mouseX, mouseY, 0);
    }

    @WrapOperation(method = "drawInForeground",
                   at = @At(value = "INVOKE",
                            target = "Lgregtech/api/gui/widgets/GhostCircuitSlotWidget;drawHoveringText(Lnet/minecraft/item/ItemStack;Ljava/util/List;III)V"))
    private void addCustomTooltip(GhostCircuitSlotWidget instance, ItemStack itemStack, List<String> list, int i, int j,
                                  int k,
                                  Operation<Void> original) {
        String extraTooltip;
        if (labs$showingGui)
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
                labs$togglePanel();
                return;
            }
        }

        if (labs$showingGui) {
            for (var widget : labs$gui.getModularUI().guiWidgets.values()) {
                if (widget.mouseClicked(mouseX, mouseY, button)) {
                    cir.setReturnValue(true);
                    return;
                }
            }
        }
    }

    @Unique
    @Override
    public boolean keyTyped(char charTyped, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE && labs$showingGui) {
            labs$closePanel();
            return true;
        }
        return false;
    }

    @Unique
    @Override
    public void setParentPosition(Position parentPosition) {
        super.setParentPosition(parentPosition);
        if (labs$showingGui)
            labs$gui.initGui();
    }

    @Unique
    private void labs$togglePanel() {
        if (labs$showingGui) {
            labs$showingGui = false;
            ((AccessibleModularUIGui) gui.getModularUIGui()).labs$setExtraPanel(null);
            return;
        }

        labs$showingGui = true;
        // labs$getLabsPopup inits if needed
        ((AccessibleModularUIGui) gui.getModularUIGui()).labs$setExtraPanel(labs$getLabsPopup());
        labs$gui.initGui();
    }

    @Unique
    private void labs$closePanel() {
        labs$showingGui = false;
        ((AccessibleModularUIGui) gui.getModularUIGui()).labs$setExtraPanel(null);
    }

    @Unique
    private ModularUIGui labs$getLabsPopup() {
        if (labs$gui == null) {
            var builder = ModularUI.builder(GuiTextures.BACKGROUND, LABS$POPUP_WIDTH, LABS$POPUP_HEIGHT);
            builder.widget(new WidgetCloseButton(
                    LABS$POPUP_WIDTH - 5 - LABS$CLOSE_SIZE,
                    5,
                    LABS$CLOSE_SIZE,
                    LABS$CLOSE_SIZE,
                    this::labs$closePanel));
            builder.widget(new LabelWidget(5, 5, "nomilabs.gui.mte.circuit"));
            for (int i = 0; i < 8; i++) {
                for (int j = 0; j < 4; j++) {
                    int index = i * 4 + j + 1; // Skip empty circ; can be set via shift-right-click
                    builder.widget(new WidgetCircuitAppearanceSlot(
                            7 + LABS$SLOT_SIZE * j,
                            17 + LABS$SLOT_SIZE * i,
                            LABS$SLOT_SIZE,
                            LABS$SLOT_SIZE, index, () -> {
                                circuitInventory.setCircuitValue(index);
                                writeClientAction(SET_TO_N, buf -> buf.writeVarInt(index));
                                if (consumer != null) consumer.accept(this);
                            }));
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
                            .forEach(widget -> widget.setParentPosition(new Position(guiLeft, guiTop)));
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
        return labs$gui;
    }
}
