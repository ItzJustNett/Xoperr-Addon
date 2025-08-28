package com.xoperr.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.collection.DefaultedList;
import com.xoperr.addon.XoperrAddon;

public class ElytraSwapper extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Keybind> swapKey = sgGeneral.add(new KeybindSetting.Builder()
        .name("swap-key")
        .description("Key to swap elytra/chestplate")
        .defaultValue(Keybind.fromKey(-1))
        .build()
    );

    private final Setting<Boolean> autoSwap = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-swap")
        .description("Automatically swap when flying/landing")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> creativeMode = sgGeneral.add(new BoolSetting.Builder()
        .name("creative-mode")
        .description("Enable swapping in creative mode")
        .defaultValue(false)
        .build()
    );

    private boolean wasFlying = false;
    private boolean keyPressed = false;

    public ElytraSwapper() {
        super(XoperrAddon.CATEGORY, "elytra-swapper", "Swaps between elytra and chestplate");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;

        // Handle keybind - only swap once per key press
        boolean currentlyPressed = swapKey.get().isPressed();
        if (currentlyPressed && !keyPressed) {
            performSwap();
        }
        keyPressed = currentlyPressed;

        // Handle auto swap
        if (autoSwap.get()) {
            boolean isFlying = mc.player.isGliding();

            if (!wasFlying && isFlying) {
                // Started flying - swap to elytra if wearing chestplate
                ItemStack chest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
                if (isChestplate(chest)) {
                    performSwap();
                }
            } else if (wasFlying && !isFlying && mc.player.isOnGround()) {
                // Landed - swap to chestplate if wearing elytra
                ItemStack chest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
                if (chest.isOf(Items.ELYTRA)) {
                    performSwap();
                }
            }

            wasFlying = isFlying;
        }
    }

    private void performSwap() {
        if (mc.player == null || mc.interactionManager == null) return;

        // Check creative mode
        if (mc.player.isCreative() && !creativeMode.get()) return;

        int elytraSlot = -1;
        int chestplateSlot = -1;

        // Find elytra and chestplate in inventory
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                if (stack.isOf(Items.ELYTRA) && elytraSlot == -1) {
                    elytraSlot = i;
                } else if (isChestplate(stack) && chestplateSlot == -1) {
                    chestplateSlot = i;
                }
            }
        }

        // Check offhand
        ItemStack offHand = mc.player.getOffHandStack();
        if (!offHand.isEmpty()) {
            if (offHand.isOf(Items.ELYTRA) && elytraSlot == -1) {
                elytraSlot = 40; // Offhand slot
            } else if (isChestplate(offHand) && chestplateSlot == -1) {
                chestplateSlot = 40; // Offhand slot
            }
        }

        // Determine what to swap
        ItemStack currentChest = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        int targetSlot = -1;

        if (currentChest.isEmpty() && elytraSlot >= 0) {
            targetSlot = elytraSlot;
        } else if (currentChest.isOf(Items.ELYTRA) && chestplateSlot >= 0) {
            targetSlot = chestplateSlot;
        } else if (isChestplate(currentChest) && elytraSlot >= 0) {
            targetSlot = elytraSlot;
        }

        if (targetSlot >= 0) {
            swapWithChestSlot(targetSlot);
            info("Swapped " + (currentChest.isOf(Items.ELYTRA) ? "elytra → chestplate" : "chestplate → elytra"));
        }
    }

    private boolean isChestplate(ItemStack stack) {
        if (stack.isEmpty() || stack.isOf(Items.ELYTRA)) return false;

        // Check if it's equippable in chest slot
        EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
        if (equippable == null) return false;

        return equippable.slot() == EquipmentSlot.CHEST &&
            stack.getName().getString().toLowerCase().contains("chestplate");
    }

    private void swapWithChestSlot(int slot) {
        if (mc.interactionManager == null) return;

        // Convert slot number for packet
        int packetSlot = slot;
        if (slot == 40) { // Offhand
            packetSlot = 45;
        } else if (slot < 9) { // Hotbar
            packetSlot = slot + 36;
        }

        // Perform swap using click packets
        mc.interactionManager.clickSlot(0, packetSlot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(0, 6, 0, SlotActionType.PICKUP, mc.player); // Chest slot = 6
        mc.interactionManager.clickSlot(0, packetSlot, 0, SlotActionType.PICKUP, mc.player);
    }

    @Override
    public void onActivate() {
        wasFlying = mc.player != null && mc.player.isGliding();
    }
}
