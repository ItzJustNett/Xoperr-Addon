package com.xoperr.addon.modules;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Direction;
import com.xoperr.addon.XoperrAddon;

public class AutoAttack extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRotation = settings.createGroup("Rotation");

    private final Setting<Boolean> attackPassive = sgGeneral.add(new BoolSetting.Builder()
        .name("attack-passive")
        .description("Attack passive mobs")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> checkDurability = sgGeneral.add(new BoolSetting.Builder()
        .name("check-durability")
        .description("Stop attacking when weapon is low durability")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> minDurability = sgGeneral.add(new IntSetting.Builder()
        .name("min-durability")
        .description("Minimum durability to continue attacking")
        .defaultValue(5)
        .min(1)
        .max(50)
        .sliderMax(20)
        .visible(checkDurability::get)
        .build()
    );

    private final Setting<Boolean> rotationMode = sgRotation.add(new BoolSetting.Builder()
        .name("rotation-mode")
        .description("Enable automatic rotation")
        .defaultValue(false)
        .build()
    );

    private final Setting<Double> rotationAngle = sgRotation.add(new DoubleSetting.Builder()
        .name("rotation-angle")
        .description("Maximum rotation angle")
        .defaultValue(90.0)
        .min(10.0)
        .max(180.0)
        .sliderMax(180.0)
        .visible(rotationMode::get)
        .build()
    );

    private final Setting<Double> rotationSpeed = sgRotation.add(new DoubleSetting.Builder()
        .name("rotation-speed")
        .description("Rotation speed")
        .defaultValue(1.0)
        .min(0.1)
        .max(5.0)
        .sliderMax(3.0)
        .visible(rotationMode::get)
        .build()
    );

    private final Setting<Boolean> autoAlign = sgRotation.add(new BoolSetting.Builder()
        .name("auto-align")
        .description("Auto-align to cardinal directions")
        .defaultValue(false)
        .visible(rotationMode::get)
        .build()
    );

    private float rotationProgress = 0.0f;
    private boolean rotatingRight = true;
    private float baseYaw = 0.0f;

    public AutoAttack() {
        super(XoperrAddon.CATEGORY, "auto-attack", "Automatically attacks entities and rotates view");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        // Handle rotation mode
        if (rotationMode.get()) {
            handleRotation();
        }

        // Handle auto attack
        if (mc.player.getAttackCooldownProgress(0.0f) == 1.0f) {
            attemptAttack();
        }
    }

    private void handleRotation() {
        if (mc.player == null) return;

        Direction facing = mc.player.getHorizontalFacing();
        if (autoAlign.get() && (facing == Direction.UP || facing == Direction.DOWN)) {
            return; // Invalid facing for auto-align
        }

        double angle = rotationAngle.get();
        double speed = rotationSpeed.get();

        if (rotatingRight) {
            rotationProgress += speed;
            if (rotationProgress >= angle) {
                rotationProgress = (float) angle;
                rotatingRight = false;
            }
        } else {
            rotationProgress -= speed;
            if (rotationProgress <= -angle) {
                rotationProgress = (float) -angle;
                rotatingRight = true;
            }
        }

        float targetYaw = baseYaw + rotationProgress;
        mc.player.setYaw(targetYaw);
    }

    private void attemptAttack() {
        if (mc.crosshairTarget instanceof EntityHitResult entityHit) {
            if (entityHit.getEntity() instanceof LivingEntity target) {

                // Skip players
                if (target instanceof PlayerEntity) return;

                // Check passive mob setting
                if (target instanceof PassiveEntity && !attackPassive.get()) return;

                // Check if shielding
                if (isShielding()) return;

                // Check durability
                ItemStack mainHand = mc.player.getMainHandStack();
                if (checkDurability.get() && isDamageable(mainHand)) {
                    int durability = mainHand.getMaxDamage() - mainHand.getDamage();
                    if (durability <= minDurability.get()) {
                        info("Auto-Attack disabled: Low durability");
                        toggle();
                        return;
                    }
                }

                // Check weapon requirement for hostile mobs
                if (target instanceof HostileEntity && !isWeapon(mainHand)) {
                    return;
                }

                // Attack the entity
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private boolean isShielding() {
        return mc.player.isUsingItem() && mc.player.getActiveItem().getItem() instanceof ShieldItem;
    }

    private boolean isDamageable(ItemStack stack) {
        return stack.isDamageable() && !stack.isEmpty();
    }

    private boolean isWeapon(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String itemName = stack.getItem().toString().toLowerCase();
        return itemName.contains("sword") || itemName.contains("axe") || itemName.contains("trident");
    }

    @Override
    public void onActivate() {
        rotationProgress = 0.0f;
        rotatingRight = true;

        if (mc.player != null) {
            if (autoAlign.get()) {
                Direction facing = mc.player.getHorizontalFacing();
                switch (facing) {
                    case NORTH -> baseYaw = 180.0f;
                    case EAST -> baseYaw = -90.0f;
                    case SOUTH -> baseYaw = 0.0f;
                    case WEST -> baseYaw = 90.0f;
                    default -> baseYaw = mc.player.getYaw();
                }
                mc.player.setYaw(baseYaw);
            } else {
                baseYaw = mc.player.getYaw();
            }
        }
    }
}
