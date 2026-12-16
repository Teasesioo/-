package com.example.autoshieldbreaker;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ConfigScreen extends Screen {

    private static final int MAX_DELAY_TICKS = 20;
    private final Screen parent;

    private ButtonWidget enabledButton;
    private ButtonWidget autoReturnButton;
    private DelaySlider delaySlider;
    private ButtonWidget actionBarButton;

    public ConfigScreen(Screen parent) {
        super(Text.literal("Настройки Auto Shield Breaker"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig config = ModConfig.get();
        int centerX = this.width / 2;
        int startY = this.height / 4;
        int widgetWidth = 220;
        int widgetHeight = 20;
        int spacing = 26;

        enabledButton = ButtonWidget.builder(getEnabledText(config.enabled), button -> {
            config.enabled = !config.enabled;
            button.setMessage(getEnabledText(config.enabled));
        }).dimensions(centerX - widgetWidth / 2, startY, widgetWidth, widgetHeight).build();
        this.addDrawableChild(enabledButton);

        autoReturnButton = ButtonWidget.builder(getAutoReturnText(config.autoReturnSlot), button -> {
            config.autoReturnSlot = !config.autoReturnSlot;
            button.setMessage(getAutoReturnText(config.autoReturnSlot));
            delaySlider.active = config.autoReturnSlot;
        }).dimensions(centerX - widgetWidth / 2, startY + spacing, widgetWidth, widgetHeight).build();
        this.addDrawableChild(autoReturnButton);

        delaySlider = new DelaySlider(
                centerX - widgetWidth / 2,
                startY + spacing * 2,
                widgetWidth,
                widgetHeight,
                config.returnDelayTicks
        );
        delaySlider.active = config.autoReturnSlot;
        this.addDrawableChild(delaySlider);

        actionBarButton = ButtonWidget.builder(getActionBarText(config.showActionBarMessages), button -> {
            config.showActionBarMessages = !config.showActionBarMessages;
            button.setMessage(getActionBarText(config.showActionBarMessages));
        }).dimensions(centerX - widgetWidth / 2, startY + spacing * 3, widgetWidth, widgetHeight).build();
        this.addDrawableChild(actionBarButton);

        int bottomY = startY + spacing * 4 + 12;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить"), button -> {
            ModConfig.reset();
            this.clearAndInit();
        }).dimensions(centerX - widgetWidth / 2, bottomY, 105, widgetHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> close())
                .dimensions(centerX + 5, bottomY, 105, widgetHeight)
                .build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        ModConfig.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    private static Text getEnabledText(boolean value) {
        return Text.literal("Мод: ").append(
                value ? Text.literal("ВКЛ").formatted(Formatting.GREEN)
                      : Text.literal("ВЫКЛ").formatted(Formatting.RED)
        );
    }

    private static Text getAutoReturnText(boolean value) {
        return Text.literal("Возврат слота: ").append(
                value ? Text.literal("ВКЛ").formatted(Formatting.GREEN)
                      : Text.literal("ВЫКЛ").formatted(Formatting.RED)
        );
    }

    private static Text getActionBarText(boolean value) {
        return Text.literal("ActionBar: ").append(
                value ? Text.literal("ВКЛ").formatted(Formatting.GREEN)
                      : Text.literal("ВЫКЛ").formatted(Formatting.RED)
        );
    }

    private static class DelaySlider extends SliderWidget {

        public DelaySlider(int x, int y, int width, int height, int initialTicks) {
            super(x, y, width, height, Text.empty(), (double) initialTicks / MAX_DELAY_TICKS);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            int ticks = (int) Math.round(this.value * MAX_DELAY_TICKS);
            this.setMessage(Text.literal("Задержка возврата: " + ticks + " тик."));
        }

        @Override
        protected void applyValue() {
            ModConfig.get().returnDelayTicks = (int) Math.round(this.value * MAX_DELAY_TICKS);
        }
    }
}
