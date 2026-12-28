package com.nomiceu.nomilabs.gregtech.mixinhelper;

import com.nomiceu.nomilabs.LabsTextures;
import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.IRenderContext;
import gregtech.api.gui.Widget;
import net.minecraft.client.renderer.GlStateManager;

public class WidgetCloseButton extends Widget {

    private final Runnable onClicked;

    public WidgetCloseButton(int x, int y, int width, int height, Runnable onClicked) {
        super(x, y, width, height);
        this.onClicked = onClicked;
    }

    @Override
    public void drawInBackground(int mouseX, int mouseY, float partialTicks, IRenderContext context) {
        LabsTextures.CLOSE_PANEL_ICON.draw(getPosition().x, getPosition().y, getSize().width, getSize().height);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (isMouseOverElement(mouseX, mouseY) && gui != null && button == 0) {
            onClicked.run();
            return true;
        }
        return false;
    }
}
