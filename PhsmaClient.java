package dev.phsma;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class PhsmaClient implements ClientModInitializer {
    static boolean hud = true;
    static boolean sprint = false;
    private int oldFov = -1;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("phsma", "main"));
        KeyMapping zoom = key("zoom", InputConstants.KEY_C, category);
        KeyMapping sprintKey = key("sprint", InputConstants.KEY_V, category);
        KeyMapping hudKey = key("hud", InputConstants.KEY_RSHIFT, category);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (sprintKey.consumeClick()) sprint = !sprint;
            while (hudKey.consumeClick()) hud = !hud;
            if (sprint && mc.player != null && mc.options.keyUp.isDown()) {
                mc.player.setSprinting(!mc.player.isUsingItem() && !mc.player.isShiftKeyDown()
                        && !mc.player.horizontalCollision
                        && mc.player.getFoodData().getFoodLevel() > 6);
            }
            zoom(mc, zoom.isDown());
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("phsma", "hud"),
                (graphics, delta) -> { if (hud) Hud.draw(graphics); });
    }

    private void zoom(Minecraft mc, boolean held) {
        if (held && oldFov < 0) {
            oldFov = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!held && oldFov >= 0) {
            mc.options.fov().set(oldFov);
            oldFov = -1;
        }
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.phsma." + name, code, category));
    }
}
