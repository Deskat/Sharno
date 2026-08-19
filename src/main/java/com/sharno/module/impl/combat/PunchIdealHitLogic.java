package com.sharno.module.impl.combat;

import com.sharno.module.setting.BooleanSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ShovelItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Fabric adaptation of Punch-main22's {@code IdealHitUtils}.  Aura owns the
 * setting, while this component owns the stateful water-critical windows.
 */
final class PunchIdealHitLogic {

    private static final int WATER_CRIT_INTENT_TICKS = 8;
    private static final int WATER_CRIT_CONTACT_TICKS = 10;
    private static final double WATER_CRIT_MIN_UPWARD_VELOCITY = 0.05D;

    private int lastWaterContactAge = Integer.MIN_VALUE;
    private int lastWaterCritIntentAge = Integer.MIN_VALUE;

    float attackCooldown(ClientPlayerEntity player) {
        Item item = player.getMainHandStack().getItem();
        if (item == Items.AIR) {
            return 0.90F;
        }
        return item instanceof AxeItem || item instanceof ShovelItem ? 0.95F : 0.93F;
    }

    boolean canCritical(MinecraftClient client, ClientPlayerEntity player, LivingEntity target,
                        BooleanSetting smartCrit) {
        this.updateWaterCritState(client, player);

        if (this.isInCobweb(player)) {
            return true;
        }
        if (this.isTryingWaterCrit(client, player)) {
            return this.isWaterCritWindow(player);
        }

        boolean vanillaCritical = !player.isOnGround()
            && player.getVelocity().y < 0.0D
            && player.fallDistance > 0.0F;

        if (this.isJumpCriticalIntent(client, player)) {
            return this.isJumpCriticalWindow(player);
        }
        if (this.cannotPerformCritical(client, player)) {
            return true;
        }
        return smartCrit.value() ? player.isOnGround() || vanillaCritical : vanillaCritical;
    }

    void reset() {
        this.lastWaterContactAge = Integer.MIN_VALUE;
        this.lastWaterCritIntentAge = Integer.MIN_VALUE;
    }

    private boolean isJumpCriticalIntent(MinecraftClient client, ClientPlayerEntity player) {
        // Punch gates this branch through NoJumpDelay. Sharno has no separate
        // NoJumpDelay module, so the equivalent intent is an actively held
        // vanilla jump key while the player is airborne.
        return client.options != null && client.options.jumpKey.isPressed() && !player.isOnGround();
    }

    private boolean isJumpCriticalWindow(ClientPlayerEntity player) {
        return !player.isOnGround()
            && player.getVelocity().y < 0.0D
            && !player.isTouchingWater()
            && !player.isSubmergedInWater()
            && !player.isInLava()
            && !player.isClimbing()
            && !player.hasVehicle()
            && !player.getAbilities().flying
            && !player.hasStatusEffect(StatusEffects.LEVITATION)
            && !player.hasStatusEffect(StatusEffects.SLOW_FALLING)
            && !player.hasStatusEffect(StatusEffects.BLINDNESS)
            && !player.isGliding()
            && !this.isInCobweb(player);
    }

    private void updateWaterCritState(MinecraftClient client, ClientPlayerEntity player) {
        if (client.world == null) {
            this.reset();
            return;
        }
        if (!this.isNearWaterSurface(client, player)) {
            return;
        }

        this.lastWaterContactAge = player.age;
        if (client.options != null
                && client.options.jumpKey.isPressed()
                && !player.isOnGround()
                && !player.isSubmergedInWater()
                && player.getVelocity().y > WATER_CRIT_MIN_UPWARD_VELOCITY) {
            this.lastWaterCritIntentAge = player.age;
        }
    }

    private boolean isTryingWaterCrit(MinecraftClient client, ClientPlayerEntity player) {
        return client.options != null
            && client.options.jumpKey.isPressed()
            && player.age - this.lastWaterCritIntentAge <= WATER_CRIT_INTENT_TICKS
            && player.age - this.lastWaterContactAge <= WATER_CRIT_CONTACT_TICKS;
    }

    private boolean isWaterCritWindow(ClientPlayerEntity player) {
        return !player.isOnGround()
            && !player.isTouchingWater()
            && !player.isSubmergedInWater()
            && player.fallDistance > 0.0F
            && player.getVelocity().y < 0.0D;
    }

    private boolean isNearWaterSurface(MinecraftClient client, ClientPlayerEntity player) {
        BlockPos below = BlockPos.ofFloored(player.getPos().add(0.0D, -0.4D, 0.0D));
        return player.isTouchingWater()
            || player.isSubmergedInWater()
            || client.world.getBlockState(below).isOf(Blocks.WATER);
    }

    private boolean cannotPerformCritical(MinecraftClient client, ClientPlayerEntity player) {
        BlockPos waterPosition = BlockPos.ofFloored(
            player.getPos().add(0.0D, player.getHeight() / 2.0F, 0.0D)
        );
        boolean lowCeiling = player.isOnGround() && this.hasLowCeiling(client, player);
        return player.isInLava()
            || player.isClimbing()
            || client.world.getBlockState(waterPosition).isOf(Blocks.WATER)
            || player.hasStatusEffect(StatusEffects.LEVITATION)
            || player.hasStatusEffect(StatusEffects.SLOW_FALLING)
            || player.hasStatusEffect(StatusEffects.BLINDNESS)
            || this.isInCobweb(player)
            || player.isGliding()
            || player.hasVehicle()
            || player.getAbilities().flying
            || player.isTouchingWater()
            || lowCeiling;
    }

    private boolean hasLowCeiling(MinecraftClient client, ClientPlayerEntity player) {
        Box box = player.getBoundingBox().contract(0.03D);
        Box headBox = new Box(box.minX, box.maxY, box.minZ, box.maxX, box.maxY + 0.32D, box.maxZ);
        for (BlockPos position : BlockPos.iterate(
                MathHelper.floor(headBox.minX), MathHelper.floor(headBox.minY), MathHelper.floor(headBox.minZ),
                MathHelper.floor(headBox.maxX), MathHelper.floor(headBox.maxY), MathHelper.floor(headBox.maxZ))) {
            var state = client.world.getBlockState(position);
            if (!state.isAir() && !state.getCollisionShape(client.world, position).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean isInCobweb(ClientPlayerEntity player) {
        Box box = player.getBoundingBox();
        for (BlockPos position : BlockPos.iterate(
                MathHelper.floor(box.minX), MathHelper.floor(box.minY), MathHelper.floor(box.minZ),
                MathHelper.floor(box.maxX), MathHelper.floor(box.maxY), MathHelper.floor(box.maxZ))) {
            if (player.getWorld().getBlockState(position).isOf(Blocks.COBWEB)) {
                return true;
            }
        }
        return false;
    }
}
