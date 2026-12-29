package com.nomiceu.nomilabs.gregtech.mixinhelper;

import java.awt.Rectangle;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Keyboard;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.widgets.ImageWidget;
import gregtech.api.gui.widgets.WidgetGroup;
import gregtech.api.util.Position;

/**
 * A closable popup, for use outside the main GUI area. Starts closed, and handles its own JEI exclusion area.
 * <p>
 * Contents should be added to {@link #panel}.
 * <p>
 * Note that this widget itself should never be hidden, as hidden widget groups can break JEI lookups. Use
 * {@link #setOpen} instead.
 */
public class PopupWidget extends WidgetGroup {

    private static final int CLOSE_SIZE = 9;

    protected final WidgetGroup panel;
    private final String extraAreaId;

    public PopupWidget(int x, int y, int width, int height, String extraAreaId) {
        super(x, y, width, height);
        this.extraAreaId = extraAreaId;

        panel = new WidgetGroup(0, 0, width, height);
        panel.addWidget(new ImageWidget(0, 0, width, height, GuiTextures.BACKGROUND));
        panel.addWidget(new WidgetCloseButton(width - 5 - CLOSE_SIZE, 5, CLOSE_SIZE, CLOSE_SIZE,
                () -> setOpen(false)));
        panel.setVisible(false);
        addWidget(panel);
    }

    public boolean isOpen() {
        return panel.isVisible();
    }

    public void setOpen(boolean open) {
        panel.setVisible(open);
        updateExtraArea();
    }

    /**
     * Returns the JEI exclusion area, or null if there is none.
     */
    @Nullable
    protected Rectangle getExtraArea() {
        return isOpen() ? panel.toRectangleBox() : null;
    }

    @Override
    public boolean keyTyped(char charTyped, int keyCode) {
        // Let contents handle the key first, so that text fields are saved
        if (super.keyTyped(charTyped, keyCode)) return true;
        if (keyCode != Keyboard.KEY_ESCAPE || !isOpen()) return false;

        setOpen(false);
        return true;
    }

    @Override
    public void setParentPosition(Position parentPosition) {
        super.setParentPosition(parentPosition);
        updateExtraArea();
    }

    private void updateExtraArea() {
        // If inside another widget group, position is set before the GUI is
        if (gui == null) return;

        var modularUIGui = (AccessibleModularUIGui) gui.getModularUIGui();
        Rectangle area = getExtraArea();
        if (area == null) modularUIGui.labs$removeExtraArea(extraAreaId);
        else modularUIGui.labs$addExtraArea(extraAreaId, area);
    }
}
