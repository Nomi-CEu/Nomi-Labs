package com.nomiceu.nomilabs.gregtech.mixinhelper;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.IRenderContext;
import gregtech.api.gui.Widget;

public class WidgetCloseButton extends Widget {


    public WidgetCloseButton(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Override
    public void drawInBackground(int mouseX, int mouseY, float partialTicks, IRenderContext context) {
        GuiTextures.BUTTON_CLEAR_GRID.draw(getPosition().x, getPosition().y, getSize().width, getSize().height);
    }
}
