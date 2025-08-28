package com.xoperr.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import com.xoperr.addon.XoperrAddon;

import java.util.Random;

public class RandomTimerCombat extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("Attack range")
        .defaultValue(4.5)
        .min(1.0)
        .max(6.0)
        .sliderMax(6.0)
        .build()
    );

    private final Setting<Integer> minDelay = sgGeneral.add(new IntSetting.Builder()
        .name("min-delay")
        .description("Minimum delay between attacks (ms)")
        .defaultValue(50)
        .min(0)
        .max(1000)
        .sliderMax(1000)
        .build()
    );

    private final Setting<Integer> maxDelay = sgGeneral.add(new IntSetting.Builder()
        .name("max-delay")
        .description("Maximum delay between attacks (ms)")
        .defaultValue(200)
        .min(0)
        .max(1000)
        .sliderMax(1000)
        .build()
    );

    private final Setting<Boolean> ignorePlayer = sgGeneral.add(new BoolSetting.Builder()
        .name("ignore-players")
        .description("Don't attack players")
        .defaultValue(true)
        .build()
    );

    private long lastAttack = 0;
    private long nextAttackDelay = 0;
    private final Random random = new Random();

    public RandomTimerCombat() {
        super(XoperrAddon.CATEGORY, "random-timer-combat", "Attacks entities with random timing");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        long currentTime = System.currentTimeMillis();

        if (currentTime - lastAttack < nextAttackDelay) return;

        LivingEntity target = getTarget();
        if (target == null) return;

        // Attack the target
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);

        // Set random delay for next attack
        int min = minDelay.get();
        int max = maxDelay.get();
        nextAttackDelay = min + random.nextInt(Math.max(1, max - min));
        lastAttack = currentTime;
    }

    private LivingEntity getTarget() {
        double bestDistance = Double.MAX_VALUE;
        LivingEntity bestTarget = null;

        for (LivingEntity entity : mc.world.getEntitiesByClass(LivingEntity.class,
            mc.player.getBoundingBox().expand(range.get()),
            e -> e != mc.player && e.isAlive())) {

            if (ignorePlayer.get() && entity instanceof PlayerEntity) continue;

            double distance = mc.player.distanceTo(entity);
            if (distance < bestDistance) {
                bestDistance = distance;
                bestTarget = entity;
            }
        }

        return bestTarget;
    }

    @Override
    public void onActivate() {
        lastAttack = 0;
        nextAttackDelay = 0;
    }
}
