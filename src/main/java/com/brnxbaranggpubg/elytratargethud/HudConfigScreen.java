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
        int buttonWidth = Math.min(248, this.width - 24);
        int left = (this.width - buttonWidth) / 2;
        int row = this.height < 330 ? 22 : 25;
        int blockHeight = row * 7 + 20;
        int top = Math.max(42, (this.height - blockHeight) / 2);

        addRenderableWidget(Button.builder(hudEnabledLabel(), button -> update(() ->
                ElytraTargetHudClient.settings.enabled = !ElytraTargetHudClient.settings.enabled))
                .bounds(left, top, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(previewLabel(), button -> update(() ->
                ElytraTargetHudClient.settings.fakePlayerPreview =
                        !ElytraTargetHudClient.settings.fakePlayerPreview))
                .bounds(left, top + row, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(rangeLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.range = settings.range == 32 ? 64 : settings.range == 64 ? 96
                    : settings.range == 96 ? 128 : 32;
        })).bounds(left, top + row * 2, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(themeLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.theme = "CYAN".equals(settings.theme) ? "PURPLE"
                    : "PURPLE".equals(settings.theme) ? "RED" : "CYAN";
        })).bounds(left, top + row * 3, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(positionLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.position = switch (settings.position) {
                case "TOP_LEFT" -> "TOP_RIGHT";
                case "TOP_RIGHT" -> "BOTTOM_RIGHT";
                case "BOTTOM_RIGHT" -> "BOTTOM_LEFT";
                default -> "TOP_LEFT";
            };
        })).bounds(left, top + row * 4, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(flightLabel(), button -> update(() ->
                ElytraTargetHudClient.settings.showOwnFlight =
                        !ElytraTargetHudClient.settings.showOwnFlight))
                .bounds(left, top + row * 5, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(forecastLabel(), button -> update(() -> {
            var settings = ElytraTargetHudClient.settings;
            settings.forecastSeconds = settings.forecastSeconds >= 4 ? 1 : settings.forecastSeconds + 1;
        })).bounds(left, top + row * 6, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.elytratargethud.done"),
                button -> onClose()).bounds(left, top + row * 7, buttonWidth, 20).build());
    }

    private Component hudEnabledLabel() {
        return Component.translatable("gui.elytratargethud.enabled",
                ElytraTargetHudClient.settings.enabled
                        ? Component.translatable("options.on") : Component.translatable("options.off"));
    }

    private Component previewLabel() {
        return Component.translatable("gui.elytratargethud.fake_preview",
                ElytraTargetHudClient.settings.fakePlayerPreview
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
        int panelWidth = Math.min(280, this.width - 12);
        int panelLeft = (this.width - panelWidth) / 2;
        graphics.fill(0, 0, this.width, this.height, 0xD90A1019);
        graphics.fill(panelLeft, 18, panelLeft + panelWidth,
                this.height - 16, 0xEE151F2B);
        graphics.fill(panelLeft, 18, panelLeft + panelWidth, 20, 0xFF43D6C1);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 27, 0xFFF4F7FB);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.elytratargethud.subtitle"),
                this.width / 2, 39, 0xFF9AAABD);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
