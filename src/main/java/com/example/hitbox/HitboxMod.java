package com.example.hitbox;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class HitboxMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HitboxConfig.load();

        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("hitbox", "main"));

        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.hitbox.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.hitbox.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (toggleKey.consumeClick()) {
                HitboxConfig.enabled = !HitboxConfig.enabled;
                HitboxConfig.save();
                client.player.sendSystemMessage(
                    Component.literal("Hitbox expander: " + (HitboxConfig.enabled ? "ON" : "OFF")));
            }
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new HitboxScreen(null));
            }
        });
    }
}
