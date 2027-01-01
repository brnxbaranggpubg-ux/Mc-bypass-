package com.brnxbaranggpubg.elytratargethud;

import com.mojang.blaze3d.platform.InputConstants;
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

/**
 * Client-side, visual-only HUD. It does not aim, attack, or modify packets.
 */
public final class ElytraTargetHudClient implements ClientModInitializer {
    private static final String MOD_ID = "elytratargethud";
    private static final ResourceLocation HUD_LAYER =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "elytra_target_hud");
    private static final int PANEL_WIDTH = 190;
    private static final int PANEL_HEIGHT = 58;
    private static final double MAX_RANGE_SQUARED = 96.0 * 96.0;

    private static KeyMapping toggleHudKey;
    private static boolean hudEnabled = true;
    private static float visibility;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.elytratargethud.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.misc"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.consumeClick()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    String state = hudEnabled ? "ON" : "OFF";
                    client.player.displayClientMessage(
                            Component.literal("Elytra Target HUD: " + state + " (Right Shift)"),
                            true
                    );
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

        float targetVisibility = hudEnabled ? 1.0F : 0.0F;
        visibility += (targetVisibility - visibility) * 0.24F;
        if (visibility < 0.015F) {
            visibility = 0.0F;
            return;
        }

        Player target = findNearestGlidingPlayer(minecraft);
        String targetName = target == null ? "NO TARGET" : target.getName().getString();
        String status = target == null
                ? "Waiting for Elytra player"
                : String.format("GLIDING  /  %dm",
                        (int) Math.round(Math.sqrt(minecraft.player.distanceToSqr(target))));

        float eased = easeOutCubic(Math.min(visibility, 1.0F));
        int panelX = 14 - Math.round((1.0F - eased) * 24.0F);
        int panelY = 18;
        int shadow = withAlpha(0x88000000, eased);
        int background = withAlpha(0xEB151D28, eased);
        int accent = withAlpha(0xFF43D6C1, eased);
        int muted = withAlpha(0xFF9AAABD, eased);
        int primary = withAlpha(0xFFFFFFFF, eased);

        graphics.fill(panelX + 3, panelY + 3, panelX + PANEL_WIDTH + 3,
                panelY + PANEL_HEIGHT + 3, shadow);
        graphics.fill(panelX, panelY, panelX + PANEL_WIDTH,
                panelY + PANEL_HEIGHT, background);
        graphics.fill(panelX, panelY, panelX + 3,
                panelY + PANEL_HEIGHT, accent);
        graphics.drawString(minecraft.font, "ELYTRA TARGET",
                panelX + 11, panelY + 7, muted, false);
        graphics.fill(panelX + 10, panelY + 18, panelX + PANEL_WIDTH - 10,
                panelY + 19, withAlpha(0xFF344252, eased));
        graphics.drawString(minecraft.font, targetName,
                panelX + 11, panelY + 24, primary, true);
        graphics.drawString(minecraft.font, status,
                panelX + 11, panelY + 41, target == null ? muted : accent, false);

        long now = System.currentTimeMillis();
        float pulse = 0.55F + 0.45F * (0.5F + 0.5F * (float) Math.sin(now / 220.0));
        graphics.fill(panelX + PANEL_WIDTH - 20, panelY + 8,
                panelX + PANEL_WIDTH - 11, panelY + 17,
                withAlpha(target == null ? 0xFF9AAABD : 0xFF43D6C1, eased * pulse));

        int scanTravel = PANEL_WIDTH - 34;
        int scanOffset = 1 + (int) ((now / 8L) % scanTravel);
        graphics.fill(panelX + 8, panelY + PANEL_HEIGHT - 3,
                panelX + PANEL_WIDTH - 8, panelY + PANEL_HEIGHT - 2,
                withAlpha(0xFF273543, eased));
        graphics.fill(panelX + 8 + scanOffset, panelY + PANEL_HEIGHT - 3,
                panelX + 8 + scanOffset + 18, panelY + PANEL_HEIGHT - 2,
                withAlpha(0xFF43D6C1, eased * pulse));
    }

    private static Player findNearestGlidingPlayer(Minecraft minecraft) {
        Player nearest = null;
        double nearestDistanceSquared = MAX_RANGE_SQUARED;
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

    private static float easeOutCubic(float value) {
        float inverse = 1.0F - value;
        return 1.0F - inverse * inverse * inverse;
    }

    private static int withAlpha(int argb, float multiplier) {
        int originalAlpha = (argb >>> 24) & 0xFF;
        int alpha = Math.max(0, Math.min(255, Math.round(originalAlpha * multiplier)));
        return (alpha << 24) | (argb & 0x00FFFFFF);
    }
}
