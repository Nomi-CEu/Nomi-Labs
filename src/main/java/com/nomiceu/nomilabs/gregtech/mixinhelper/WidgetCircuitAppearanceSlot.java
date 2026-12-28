package com.nomiceu.nomilabs.gregtech.mixinhelper;

import javax.annotation.Nullable;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.IRenderContext;
import gregtech.api.gui.Widget;
import gregtech.api.gui.resources.IGuiTexture;
import gregtech.api.gui.resources.ItemStackTexture;
import gregtech.api.recipes.ingredients.IntCircuitIngredient;
import net.minecraft.client.renderer.GlStateManager;

/**
 * A widget which appears like a circuit.
 */
public class WidgetCircuitAppearanceSlot extends Widget {

    private static final int ICON_SIZE = 16;

    protected final IGuiTexture icon;
    protected final Runnable onClick;

    public WidgetCircuitAppearanceSlot(int x, int y, int width, int height, int circ, Runnable onClick) {
        super(x, y, width, height);
        icon = new ItemStackTexture(IntCircuitIngredient.getIntegratedCircuit(circ));
        this.onClick = onClick;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (isMouseOverElement(mouseX, mouseY) && gui != null && button == 0) {
            onClick.run();
            return true;
        }
        return false;
    }

    @Override
    public void drawInBackground(int mouseX, int mouseY, float partialTicks, IRenderContext context) {
        GuiTextures.SLOT.draw(getPosition().x, getPosition().y, getSize().width, getSize().height);

        int r = this.getSize().getHeight() / 2;
        int x = this.getPosition().x + r;
        int y = this.getPosition().y + r;

        icon.draw(x - ICON_SIZE / 2f, y - ICON_SIZE / 2f, ICON_SIZE, ICON_SIZE);

        if (isMouseOverElement(mouseX, mouseY)) {
            GlStateManager.disableDepth();
            GlStateManager.colorMask(true, true, true, false);
            drawSolidRect(getPosition().x + 1, getPosition().y + 1, 16, 16, -2130706433);
            GlStateManager.colorMask(true, true, true, true);
            GlStateManager.enableDepth();
            GlStateManager.enableBlend();
        }
    }
}
