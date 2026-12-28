package com.nomiceu.nomilabs.gregtech.mixinhelper;

import java.awt.Rectangle;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.init.Items;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.resources.ItemStackTexture;
import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.gui.widgets.ImageWidget;
import gregtech.api.gui.widgets.LabelWidget;
import gregtech.api.gui.widgets.TextFieldWidget2;
import gregtech.api.gui.widgets.WidgetGroup;
import gregtech.api.util.Position;

/**
 * A button to the left of the gui, which opens a panel to set the refresh time of ME stocking inputs.
 */
public class RefreshTimeWidget extends WidgetGroup {

    private static final String TITLE_KEY = "nomilabs.gui.stocking.refresh_time";
    private static final String EXTRA_AREA_ID = "refreshTimeWidget";

    private static final int BUTTON_SIZE = 20;
    private static final int PANEL_WIDTH = 82;
    private static final int PANEL_HEIGHT = 58;
    private static final int CLOSE_SIZE = 9;
    private static final int FIELD_WIDTH = 72;

    private final WidgetGroup button = new WidgetGroup(PANEL_WIDTH - BUTTON_SIZE, 0, BUTTON_SIZE, BUTTON_SIZE);
    private final WidgetGroup panel = new WidgetGroup(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

    public RefreshTimeWidget(IntSupplier getter, IntConsumer setter) {
        super(-PANEL_WIDTH, 0, PANEL_WIDTH, PANEL_HEIGHT);

        button.addWidget(new ClickButtonWidget(0, 0, BUTTON_SIZE, BUTTON_SIZE, "", data -> {
            if (data.isClient) setPanelOpen(true);
        }).setShouldClientCallback(true).setTooltipText(TITLE_KEY));
        button.addWidget(new ImageWidget(2, 2, 16, 16, new ItemStackTexture(Items.CLOCK)));

        panel.addWidget(new ImageWidget(0, 0, PANEL_WIDTH, PANEL_HEIGHT, GuiTextures.BACKGROUND));
        panel.addWidget(new WidgetCloseButton(PANEL_WIDTH - 5 - CLOSE_SIZE, 5, CLOSE_SIZE, CLOSE_SIZE,
                () -> setPanelOpen(false)));
        panel.addWidget(new LabelWidget(PANEL_WIDTH / 2, 16, TITLE_KEY).setWidth(FIELD_WIDTH).setXCentered(true));
        panel.addWidget(new ImageWidget(5, 38, FIELD_WIDTH, 14, GuiTextures.DISPLAY));
        panel.addWidget(new TextFieldWidget2(7, 41, FIELD_WIDTH - 4, 10, () -> String.valueOf(getter.getAsInt()),
                text -> parseRefreshTime(text, setter))
                .setCentered(true)
                .setNumbersOnly(1, Integer.MAX_VALUE)
                .setMaxLength(10));
        panel.setVisible(false);

        addWidget(button);
        addWidget(panel);
    }

    private static void parseRefreshTime(String text, IntConsumer setter) {
        try {
            setter.accept(Math.max(1, Integer.parseInt(text)));
        } catch (NumberFormatException ignored) {}
    }

    private void setPanelOpen(boolean open) {
        button.setVisible(!open);
        panel.setVisible(open);
        updateExtraArea();
    }

    @Override
    public void setParentPosition(Position parentPosition) {
        super.setParentPosition(parentPosition);
        updateExtraArea();
    }

    private void updateExtraArea() {
        Rectangle area = (panel.isVisible() ? panel : button).toRectangleBox();
        ((AccessibleModularUIGui) gui.getModularUIGui()).labs$addExtraArea(EXTRA_AREA_ID, area);
    }
}
