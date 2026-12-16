package com.example.autoshieldbreaker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class AutoShieldBreakerClient implements ClientModInitializer {

    private static int previousSlot = -1;
    private static int ticksRemaining = 0;

    private KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoshieldbreaker.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModConfig config = ModConfig.get();

            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                ModConfig.save();

                if (!config.enabled && previousSlot != -1 && client.player != null) {
                    client.player.getInventory().setSelectedSlot(previousSlot);
                    previousSlot = -1;
                    ticksRemaining = 0;
                }

                if (config.showActionBarMessages && client.player != null) {
                    Text status = config.enabled
                            ? Text.literal("Auto Shield Breaker: ").append(
                                    Text.literal("ВКЛ").formatted(Formatting.GREEN, Formatting.BOLD))
                            : Text.literal("Auto Shield Breaker: ").append(
                                    Text.literal("ВЫКЛ").formatted(Formatting.RED, Formatting.BOLD));
                    client.player.sendMessage(status, true);
                }
            }

            if (previousSlot != -1 && client.player != null) {
                if (ticksRemaining > 0) {
                    ticksRemaining--;
                } else {
                    client.player.getInventory().setSelectedSlot(previousSlot);
                    previousSlot = -1;
                }
            }
        });
    }

    public static void onBeforeAttack(PlayerEntity player, Entity target) {
        ModConfig config = ModConfig.get();
        if (!config.enabled || !player.getEntityWorld().isClient()) {
            return;
        }

        if (target instanceof LivingEntity living && living.isBlocking()) {
            PlayerInventory inventory = player.getInventory();
            int currentSlot = inventory.getSelectedSlot();

            if (inventory.getStack(currentSlot).isIn(ItemTags.AXES)) {
                return;
            }

            int axeSlot = findAxeInHotbar(inventory);
            if (axeSlot != -1) {
                if (config.autoReturnSlot) {
                    if (previousSlot == -1) {
                        previousSlot = currentSlot;
                    }
                    ticksRemaining = Math.max(0, config.returnDelayTicks);
                }
                inventory.setSelectedSlot(axeSlot);
            }
        }
    }

    private static int findAxeInHotbar(PlayerInventory inventory) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isEmpty() && stack.isIn(ItemTags.AXES)) {
                return slot;
            }
        }
        return -1;
    }
}
