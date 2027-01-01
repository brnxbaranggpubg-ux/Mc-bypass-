package com.brnxbaranggpubg.elytratargethud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client-side visual HUD. Preview data is local-only; no fake network player is spawned.
 */
public final class ElytraTargetHudClient implements ClientModInitializer {
    private static final String MOD_ID = "elytratargethud";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ResourceLocation HUD_LAYER =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "elytra_target_hud");
    private static final int PANEL_WIDTH = 232;
    private static final int BASE_HEIGHT = 78;
    private static final int MARGIN = 12;
    private static final int PREVIEW_DISTANCE = 42;

    static Settings settings = new Settings();
    private static Path configPath;
    private static KeyMapping toggleHudKey;
    private static KeyMapping openSettingsKey;
    private static float visibility;

    @Override
    public void onInitializeClient() {
        configPath = Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config").resolve("elytratargethud.json");
        loadSettings();

        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elytratargethud.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.misc"
        ));
        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elytratargethud.settings",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "key.categories.misc"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.consumeClick()) {
                settings.enabled = !settings.enabled;
                saveSettings();
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.translatable(settings.enabled
                                    ? "message.elytratargethud.enabled"
                                    : "message.elytratargethud.disabled"),
                            true
                    );
                }
            }

            while (openSettingsKey.consumeClick()) {
                if (!(client.screen instanceof HudConfigScreen)) {
                    client.setScreen(new HudConfigScreen(client.screen));
                }
            }
        });

        HudLayerRegistrationCallback.EVENT.register(layeredDrawer ->
                layeredDrawer.attachLayerAfter(
                        IdentifiedLayer.MISC_OVERLAYS,
                        HUD_LAYER,
                        ElytraTargetHudClient::render
                )
        );
    }

    private static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            visibility = 0.0F;
            return;
        }

        float targetVisibility = settings.enabled ? 1.0F : 0.0F;
        visibility += (targetVisibility - visibility) * 0.28F;
        if (visibility < 0.01F) {
            visibility = 0.0F;
            return;
        }

        Player target = settings.fakePlayerPreview ? null : findNearestGlidingPlayer(minecraft);
        boolean preview = settings.fakePlayerPreview;
        boolean hasTarget = preview || target != null;
        boolean showFlight = settings.showOwnFlight && minecraft.player.isFallFlying();
        int panelHeight = BASE_HEIGHT + (showFlight ? 37 : 0);

        int guiWidth = graphics.guiWidth();
        int guiHeight = graphics.guiHeight();
        int panelX = settings.position.endsWith("RIGHT")
                ? guiWidth - PANEL_WIDTH - MARGIN : MARGIN;
        int panelY = settings.position.startsWith("BOTTOM")
                ? guiHeight - panelHeight - MARGIN : MARGIN;
        panelX = Math.max(4, Math.min(panelX, guiWidth - PANEL_WIDTH - 4));
        panelY = Math.max(4, Math.min(panelY, guiHeight - panelHeight - 4));

        float eased = easeOutCubic(Math.min(visibility, 1.0F));
        int slide = Math.round((1.0F - eased) * 14.0F);
        if (settings.position.endsWith("RIGHT")) panelX += slide;
        else panelX -= slide;

        int accent = withAlpha(themeColor(), eased);
        int muted = withAlpha(0xFF9AAABD, eased);
        int primary = withAlpha(0xFFF4F7FB, eased);
        int panel = withAlpha(0xEE111923, eased);
        int edge = withAlpha(0xFF2B3949, eased);

        graphics.fill(panelX + 3, panelY + 4, panelX + PANEL_WIDTH + 3,
                panelY + panelHeight + 4, withAlpha(0x99000000, eased));
        graphics.fill(panelX, panelY, panelX + PANEL_WIDTH,
                panelY + panelHeight, panel);
        graphics.fill(panelX, panelY, panelX + 3,
                panelY + panelHeight, accent);

        graphics.drawString(minecraft.font,
                Component.translatable("hud.elytratargethud.title"),
                panelX + 11, panelY + 8, muted, false);

        if (preview) {
            graphics.drawString(minecraft.font,
                    Component.translatable("hud.elytratargethud.preview_badge"),
                    panelX + PANEL_WIDTH - 63, panelY + 8, accent, false);
        }

        Component targetName = preview
                ? Component.translatable("hud.elytratargethud.fake_name")
                : target == null
                    ? Component.translatable("hud.elytratargethud.no_target")
                    : target.getDisplayName();
        graphics.drawString(minecraft.font, targetName,
                panelX + 11, panelY + 25, primary, true);

        Component targetStatus = preview
                ? Component.translatable("hud.elytratargethud.preview_distance", PREVIEW_DISTANCE)
                : target == null
                    ? Component.translatable("hud.elytratargethud.waiting", settings.range)
                    : Component.translatable("hud.elytratargethud.distance",
                            Math.round(Math.sqrt(minecraft.player.distanceToSqr(target))));
        graphics.drawString(minecraft.font, targetStatus,
                panelX + 11, panelY + 43, hasTarget ? accent : muted, false);

        long now = System.currentTimeMillis();
        float pulse = 0.60F + 0.40F * (0.5F + 0.5F * (float) Math.sin(now / 240.0));
        graphics.fill(panelX + PANEL_WIDTH - 19, panelY + 9,
                panelX + PANEL_WIDTH - 10, panelY + 18,
                withAlpha(hasTarget ? themeColor() : 0xFF8290A0, eased * pulse));

        if (showFlight) {
            renderOwnFlightInfo(graphics, minecraft, panelX, panelY + 61, eased, accent, muted);
        }

        graphics.fill(panelX + 9, panelY + panelHeight - 3,
                panelX + PANEL_WIDTH - 9, panelY + panelHeight - 2, edge);
        int scanTravel = PANEL_WIDTH - 38;
        int scanOffset = 1 + (int) ((now / 9L) % scanTravel);
        graphics.fill(panelX + 10 + scanOffset, panelY + panelHeight - 3,
                panelX + 24 + scanOffset, panelY + panelHeight - 2,
                withAlpha(themeColor(), eased * pulse));
    }

    private static void renderOwnFlightInfo(GuiGraphics graphics, Minecraft minecraft,
                                            int x, int y, float alpha, int accent, int muted) {
        var velocity = minecraft.player.getDeltaMovement();
        double speed = velocity.length() * 20.0;
        int altitude = (int) Math.floor(minecraft.player.getY());
        graphics.fill(x + 10, y - 5, x + PANEL_WIDTH - 10, y - 4,
                withAlpha(0xFF344252, alpha));
        graphics.drawString(minecraft.font,
                Component.translatable("hud.elytratargethud.flight",
                        String.format(java.util.Locale.ROOT, "%.1f", speed), altitude),
                x + 1, y + 1, accent, false);

        int seconds = settings.forecastSeconds;
        double predictedX = minecraft.player.getX() + velocity.x * 20.0 * seconds;
        double predictedY = minecraft.player.getY() + velocity.y * 20.0 * seconds;
        double predictedZ = minecraft.player.getZ() + velocity.z * 20.0 * seconds;
        graphics.drawString(minecraft.font,
                Component.translatable("hud.elytratargethud.route", seconds,
                        (int) Math.round(predictedX), (int) Math.round(predictedY),
                        (int) Math.round(predictedZ)),
                x + 1, y + 17, withAlpha(muted, alpha), false);
    }

    private static Player findNearestGlidingPlayer(Minecraft minecraft) {
        Player nearest = null;
        double maxDistanceSquared = (double) settings.range * settings.range;
        double nearestDistanceSquared = maxDistanceSquared;

        for (Player candidate : minecraft.level.players()) {
            if (candidate == minecraft.player || !candidate.isAlive() || !candidate.isFallFlying()) {
                continue;
            }

            double distanceSquared = minecraft.player.distanceToSqr(candidate);
            if (distanceSquared < nearestDistanceSquared) {
                nearestDistanceSquared = distanceSquared;
                nearest = candidate;
            }
        }
        return nearest;
    }

    private static int themeColor() {
        return switch (settings.theme) {
            case "PURPLE" -> 0xFFB58CFF;
            case "RED" -> 0xFFFF647C;
            default -> 0xFF43D6C1;
        };
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0F - value;
        return 1.0F - inverse * inverse * inverse;
    }

    private static int withAlpha(int argb, float multiplier) {
        int originalAlpha = (argb >>> 24) & 0xFF;
        int alpha = Math.max(0, Math.min(255, Math.round(originalAlpha * multiplier)));
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }

    static void loadSettings() {
        try {
            Files.createDirectories(configPath.getParent());
            if (Files.exists(configPath)) {
                Settings loaded = GSON.fromJson(Files.readString(configPath), Settings.class);
                if (loaded != null) settings = loaded;
            }
        } catch (Exception exception) {
            LOGGER.error("Could not load Elytra Target HUD settings; defaults will be used.", exception);
            settings = new Settings();
        }
        settings.normalize();
    }

    static void saveSettings() {
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(settings));
        } catch (IOException exception) {
            LOGGER.error("Could not save Elytra Target HUD settings.", exception);
        }
    }

    static final class Settings {
        boolean enabled = true;
        boolean fakePlayerPreview = false;
        int range = 96;
        String theme = "CYAN";
        String position = "TOP_LEFT";
        boolean showOwnFlight = true;
        int forecastSeconds = 2;

        void normalize() {
            if (range != 32 && range != 64 && range != 96 && range != 128) range = 96;
            if (!"CYAN".equals(theme) && !"PURPLE".equals(theme) && !"RED".equals(theme)) {
                theme = "CYAN";
            }
            if (!"TOP_LEFT".equals(position) && !"TOP_RIGHT".equals(position)
                    && !"BOTTOM_LEFT".equals(position) && !"BOTTOM_RIGHT".equals(position)) {
                position = "TOP_LEFT";
            }
            if (forecastSeconds < 1 || forecastSeconds > 4) forecastSeconds = 2;
        }
    }
}
