package com.brnxbaranggpubg.elytratargethud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Small, keyboard-accessible configuration screen for the HUD. */
public final class HudConfigScreen extends Screen {
    private final Screen parent;

    public HudConfigScreen(Screen parent) {
        super(Component.translatable("gui.elytratargethud.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = Math.min(230, this.width - 24);
        int left = (this.width - buttonWidth) / 2;
        int top = Math.max(62, this.height / 2 - 91);
        int row = 27;

        addRenderableWidget(Button.builder(hudEnabledLabel(), button -> update(() ->
                ElytraTargetHudClient.settings.enabled = !ElytraTargetHudClient.settings.enabled))
                .bounds(left, top, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(rangeLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.range = settings.range == 32 ? 64 : settings.range == 64 ? 96
                    : settings.range == 96 ? 128 : 32;
        })).bounds(left, top + row, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(themeLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.theme = settings.theme.equals("CYAN") ? "PURPLE"
                    : settings.theme.equals("PURPLE") ? "RED" : "CYAN";
        })).bounds(left, top + row * 2, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(positionLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.position = switch (settings.position) {
                case "TOP_LEFT" -> "TOP_RIGHT";
                case "TOP_RIGHT" -> "BOTTOM_RIGHT";
                case "BOTTOM_RIGHT" -> "BOTTOM_LEFT";
                default -> "TOP_LEFT";
            };
        })).bounds(left, top + row * 3, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(flightLabel(), button -> update(() ->
                ElytraTargetHudClient.settings.showOwnFlight =
                        !ElytraTargetHudClient.settings.showOwnFlight))
                .bounds(left, top + row * 4, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(forecastLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.forecastSeconds = settings.forecastSeconds >= 4 ? 1 : settings.forecastSeconds + 1;
        })).bounds(left, top + row * 5, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.elytratargethud.done"),
                button -> onClose()).bounds(left, top + row * 6, buttonWidth, 20).build());
    }

    private Component hudEnabledLabel() {
        return Component.translatable("gui.elytratargethud.enabled",
                ElytraTargetHudClient.settings.enabled
                        ? Component.translatable("options.on") : Component.translatable("options.off"));
    }

    private Component rangeLabel() {
        return Component.translatable("gui.elytratargethud.range", ElytraTargetHudClient.settings.range);
    }

    private Component themeLabel() {
        return Component.translatable("gui.elytratargethud.theme",
                Component.translatable("gui.elytratargethud.theme." +
                        ElytraTargetHudClient.settings.theme.toLowerCase(java.util.Locale.ROOT)));
    }

    private Component positionLabel() {
        return Component.translatable("gui.elytratargethud.position",
                Component.translatable("gui.elytratargethud.position." +
                        ElytraTargetHudClient.settings.position.toLowerCase(java.util.Locale.ROOT)));
    }

    private Component flightLabel() {
        return Component.translatable("gui.elytratargethud.flight_info",
                ElytraTargetHudClient.settings.showOwnFlight
                        ? Component.translatable("options.on") : Component.translatable("options.off"));
    }

    private Component forecastLabel() {
        return Component.translatable("gui.elytratargethud.forecast",
                ElytraTargetHudClient.settings.forecastSeconds);
    }

    private void update(Runnable change) {
        change.run();
        ElytraTargetHudClient.settings.normalize();
        ElytraTargetHudClient.saveSettings();
        Minecraft.getInstance().setScreen(new HudConfigScreen(parent));
    }

    @Override
    public void onClose() {
        ElytraTargetHudClient.saveSettings();
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xD90A1019);
        graphics.fill(this.width / 2 - 132, 28, this.width / 2 + 132,
                this.height - 25, 0xEE151F2B);
        graphics.fill(this.width / 2 - 132, 28, this.width / 2 + 132, 30, 0xFF43D6C1);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 39, 0xFFF4F7FB);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.elytratargethud.subtitle"),
                this.width / 2, 52, 0xFF9AAABD);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
