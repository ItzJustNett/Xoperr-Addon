package com.xoperr.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import com.xoperr.addon.XoperrAddon;

public class FireworkFaker extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> power = sgGeneral.add(new DoubleSetting.Builder()
        .name("power")
        .description("Firework boost power")
        .defaultValue(1.0)
        .min(0.1)
        .max(5.0)
        .sliderMax(3.0)
        .build()
    );

    private final Setting<Integer> cooldown = sgGeneral.add(new IntSetting.Builder()
        .name("cooldown")
        .description("Cooldown between boosts (ms)")
        .defaultValue(1000)
        .min(100)
        .max(5000)
        .sliderMax(3000)
        .build()
    );

    private final Setting<Boolean> autoBoost = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-boost")
        .description("Automatically boost when flying")
        .defaultValue(false)
        .build()
    );

    private long lastBoost = 0;

    public FireworkFaker() {
        super(XoperrAddon.CATEGORY, "firework-faker", "Fakes firework usage for elytra boost");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;

        // Check if player has elytra and is flying
        ItemStack chestplate = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        if (!chestplate.isOf(Items.ELYTRA) || !mc.player.isGliding()) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastBoost < cooldown.get()) return;

        boolean shouldBoost = autoBoost.get() ||
            (mc.options.useKey.isPressed() && mc.player.getMainHandStack().isEmpty());

        if (shouldBoost) {
            applyFireworkBoost();
            lastBoost = currentTime;
        }
    }

    private void applyFireworkBoost() {
        Vec3d lookDirection = mc.player.getRotationVector();
        Vec3d currentVelocity = mc.player.getVelocity();

        double boostPower = power.get();
        Vec3d boost = lookDirection.multiply(boostPower);

        mc.player.setVelocity(currentVelocity.add(boost));
    }

    @Override
    public void onActivate() {
        lastBoost = 0;
    }
}
