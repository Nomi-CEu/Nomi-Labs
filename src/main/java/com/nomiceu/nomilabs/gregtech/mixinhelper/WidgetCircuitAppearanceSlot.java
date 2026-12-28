package com.nomiceu.nomilabs.gregtech.mixinhelper;

import javax.annotation.Nullable;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.IRenderContext;
import gregtech.api.gui.Widget;
import gregtech.api.gui.resources.IGuiTexture;
import gregtech.api.gui.resources.ItemStackTexture;
import gregtech.api.recipes.ingredients.IntCircuitIngredient;

/**
 * A widget which appears like a circuit.
 */
public class WidgetCircuitAppearanceSlot extends Widget {

    private static final int ICON_SIZE = 16;

    @Nullable
    protected IGuiTexture icon;
    protected Runnable onClick;

    public WidgetCircuitAppearanceSlot(int x, int y, int width, int height, int circ) {
        super(x, y, width, height);
        if (circ != 0)
            icon = new ItemStackTexture(IntCircuitIngredient.getIntegratedCircuit(circ));
    }

    public void setCircuit(int circ) {
        if (circ == 0) icon = null;
        else icon = new ItemStackTexture(IntCircuitIngredient.getIntegratedCircuit(circ));
    }

    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }

    @Override
    public void drawInBackground(int mouseX, int mouseY, float partialTicks, IRenderContext context) {
        GuiTextures.SLOT.draw(getPosition().x, getPosition().y, getSize().width, getSize().height);

        int r = this.getSize().getHeight() / 2;
        int x = this.getPosition().x + r;
        int y = this.getPosition().y + r;

        if (icon != null)
            icon.draw(x - ICON_SIZE / 2f, y - ICON_SIZE / 2f, ICON_SIZE, ICON_SIZE);
    }
}
