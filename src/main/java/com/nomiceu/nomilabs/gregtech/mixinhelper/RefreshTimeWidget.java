package com.nomiceu.nomilabs.gregtech.mixinhelper;

import java.awt.Rectangle;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import gregtech.api.gui.GuiTextures;
import gregtech.api.gui.IRenderContext;
import gregtech.api.gui.Widget;
import gregtech.api.gui.widgets.ClickButtonWidget;
import gregtech.api.gui.widgets.ImageWidget;
import gregtech.api.gui.widgets.TextFieldWidget2;
import gregtech.api.gui.widgets.WidgetGroup;
import gregtech.api.util.Position;

public class RefreshTimeWidget extends WidgetGroup {

    private static final int BUTTON_SIZE = 20;
    private static final int WIDTH = 82;
    private static final int HEIGHT = 58;
    private static final int TEXT_WIDTH = 72;

    private final Widget openButton;
    private final Widget[] popup;
    private boolean open = false;

    public RefreshTimeWidget(int x, int y, IntSupplier getter, IntConsumer setter) {
        super(x, y, WIDTH, HEIGHT);

        openButton = new ClickButtonWidget(0, 0, BUTTON_SIZE, BUTTON_SIZE, "", data -> setOpen(true)) {

            @Override
            public void drawInBackground(int mouseX, int mouseY, float partialTicks, IRenderContext context) {
                super.drawInBackground(mouseX, mouseY, partialTicks, context);
                drawItemStack(new ItemStack(Items.CLOCK), getPosition().x + 2, getPosition().y + 2, null);
            }
        }.setShouldClientCallback(true).setTooltipText("nomilabs.gui.stocking.refresh_time");

        popup = new Widget[] {
                new ClickButtonWidget(WIDTH - 14, 4, 10, 10, "x", data -> setOpen(false)).setShouldClientCallback(true),
                new ImageWidget(5, 38, TEXT_WIDTH, 14, GuiTextures.DISPLAY),
                new TextFieldWidget2(7, 41, TEXT_WIDTH - 4, 10, () -> String.valueOf(getter.getAsInt()),
                        text -> parse(text, setter)).setCentered(true)
                        .setNumbersOnly(1, Integer.MAX_VALUE)
                        .setMaxLength(10)
        };

        addWidget(openButton);
        for (Widget widget : popup) {
            addWidget(widget);
        }
        setOpen(false);
    }

    private void setOpen(boolean open) {
        this.open = open;
        openButton.setVisible(!open);
        for (Widget widget : popup) {
            widget.setVisible(open);
        }
    }

    private static void parse(String text, IntConsumer setter) {
        try {
            setter.accept(Math.max(1, Integer.parseInt(text)));
        } catch (NumberFormatException ignored) {}
    }

    public Rectangle getCoveredArea() {
        Position pos = getPosition();
        return open ? new Rectangle(pos.x, pos.y, WIDTH, HEIGHT) :
                new Rectangle(pos.x, pos.y, BUTTON_SIZE, BUTTON_SIZE);
    }

    @Override
    public void drawInBackground(int mouseX, int mouseY, float partialTicks, IRenderContext context) {
        if (open) {
            Position pos = getPosition();
            GuiTextures.BACKGROUND.draw(pos.x, pos.y, WIDTH, HEIGHT);
            FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            List<String> lines = font.listFormattedStringToWidth(I18n.format("nomilabs.gui.stocking.refresh_time"),
                    TEXT_WIDTH);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                font.drawString(line, pos.x + (WIDTH - font.getStringWidth(line)) / 2,
                        pos.y + 16 + i * font.FONT_HEIGHT, 0x404040);
            }
        }
        super.drawInBackground(mouseX, mouseY, partialTicks, context);
    }
}
