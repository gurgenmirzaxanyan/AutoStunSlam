package autostunslam;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class AutoStunSlamClient implements ClientModInitializer {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB9C7D8;
    private static final int PANEL = 0xA9000000;

    private static boolean hudEnabled = true;
    private static KeyMapping toggleHudKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.autostunslam.toggle_hud",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                KeyMapping.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.consumeClick()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(
                            "AutoStunSlam HUD: " + (hudEnabled ? "ON" : "OFF")
                        ),
                        true
                    );
                }
            }
        });

        HudElementRegistry.attachElementAfter(
            VanillaHudElements.MISC_OVERLAYS,
            Identifier.fromNamespaceAndPath("autostunslam", "info_hud"),
            AutoStunSlamClient::renderHud
        );
    }

    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!hudEnabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        Player player = client.player;

        if (player == null || client.level == null) {
            return;
        }

        String fps = extractFps(client.fpsDebugString);
        String coordinates = String.format(
            Locale.ROOT,
            "XYZ: %.1f / %.1f / %.1f",
            player.getX(),
            player.getY(),
            player.getZ()
        );

        String biome = player.level()
            .getBiome(player.blockPosition())
            .unwrapKey()
            .map(Object::toString)
            .orElse("unknown");

        String direction = String.format(
            Locale.ROOT,
            "View: yaw %.1f°, pitch %.1f°",
            player.getYRot(),
            player.getXRot()
        );

        int left = 8;
        int top = 8;
        int lineHeight = 12;
        int panelWidth = 220;
        int panelHeight = 62;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        graphics.text(client.font, "AutoStunSlam", left + 7, top + 6, WHITE, true);
        graphics.text(client.font, "FPS: " + fps, left + 7, top + 19, MUTED, true);
        graphics.text(client.font, coordinates, left + 7, top + 19 + lineHeight, WHITE, true);
        graphics.text(client.font, "Biome: " + biome, left + 7, top + 19 + lineHeight * 2, MUTED, true);
        graphics.text(client.font, direction, left + 7, top + 19 + lineHeight * 3, WHITE, true);
    }

    private static String extractFps(String debugText) {
        if (debugText == null || debugText.isBlank()) {
            return "—";
        }

        int marker = debugText.indexOf(" fps");
        if (marker >= 0) {
            return debugText.substring(0, marker);
        }

        return debugText;
    }
}
