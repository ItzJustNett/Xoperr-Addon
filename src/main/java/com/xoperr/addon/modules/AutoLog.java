package com.xoperr.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.text.Text;
import com.xoperr.addon.XoperrAddon;

public class AutoLog extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> health = sgGeneral.add(new DoubleSetting.Builder()
        .name("health")
        .description("Health to logout at")
        .defaultValue(6.0)
        .min(0.5)
        .max(19.5)
        .sliderMax(20.0)
        .build()
    );

    private final Setting<Boolean> totem = sgGeneral.add(new BoolSetting.Builder()
        .name("disable-on-totem")
        .description("Disable when holding totem")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> onlyInCombat = sgGeneral.add(new BoolSetting.Builder()
        .name("only-in-combat")
        .description("Only logout when recently damaged")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> combatTime = sgGeneral.add(new IntSetting.Builder()
        .name("combat-time")
        .description("Time to consider in combat (seconds)")
        .defaultValue(10)
        .min(1)
        .max(60)
        .sliderMax(30)
        .visible(onlyInCombat::get)
        .build()
    );

    private long lastDamageTime = 0;

    public AutoLog() {
        super(XoperrAddon.CATEGORY, "auto-log", "Automatically disconnects when health is low");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        // Check if holding totem
        if (totem.get() && (mc.player.getMainHandStack().getItem().toString().contains("totem") ||
            mc.player.getOffHandStack().getItem().toString().contains("totem"))) {
            return;
        }

        // Update last damage time
        if (mc.player.hurtTime > 0) {
            lastDamageTime = System.currentTimeMillis();
        }

        // Check combat requirement
        if (onlyInCombat.get()) {
            long timeSinceDamage = (System.currentTimeMillis() - lastDamageTime) / 1000;
            if (timeSinceDamage > combatTime.get()) {
                return;
            }
        }

        // Check health and logout
        if (mc.player.getHealth() <= health.get()) {
            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().getConnection().disconnect(Text.literal("AutoLog: Health too low"));
            }
            toggle();
        }
    }

    @Override
    public void onActivate() {
        lastDamageTime = 0;
    }
}
