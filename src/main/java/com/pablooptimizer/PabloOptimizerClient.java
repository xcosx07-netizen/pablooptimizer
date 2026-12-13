package com.pablooptimizer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class PabloOptimizerClient implements ClientModInitializer {
    // Ticks between the pearl and the wind charge (20 ticks = 1 second)
    private static final int DELAY = 1;

    private int timer = -1;
    private int originalSlot;

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pablooptimizer.use", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.interactionManager == null) {
                timer = -1;
                return;
            }
            boolean pressed = false;
            while (key.wasPressed()) pressed = true;

            if (timer > 0) {
                timer--;
            } else if (timer == 0) {
                int wind = find(client, Items.WIND_CHARGE);
                if (wind >= 0) use(client, wind);
                client.player.getInventory().setSelectedSlot(originalSlot);
                timer = -1;
            } else if (pressed) {
                int pearl = find(client, Items.ENDER_PEARL);
                // Do nothing unless both items are in the hotbar, so no pearl is wasted
                if (pearl < 0 || find(client, Items.WIND_CHARGE) < 0) return;
                originalSlot = client.player.getInventory().getSelectedSlot();
                use(client, pearl);
                timer = DELAY - 1;
            }
        });
    }

    private static int find(MinecraftClient client, Item item) {
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    private static void use(MinecraftClient client, int slot) {
        client.player.getInventory().setSelectedSlot(slot);
        client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        client.player.swingHand(Hand.MAIN_HAND);
    }
}
