package com.sharno.module.impl.combat;

import com.sharno.module.Category;
import com.sharno.module.Module;
import com.sharno.module.setting.BooleanSetting;
import com.sharno.module.setting.GroupSetting;
import com.sharno.module.setting.ModeSetting;
import com.sharno.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.AxeItem;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.Comparator;

/**
 * Compatibility implementation of Punch-main22's Aura for Sharno's Fabric
 * module API.  The original source only exposes the SpookyTime mode, so this
 * module deliberately contains no legacy Sharno rotation algorithm.
 */
public final class PunchAuraModule extends Module {

    private static final long ATTACK_DELAY_MS = 467L;

    private static boolean suppressSprint;
    private static Rotation visualRotation;

    private final GroupSetting targets;
    private final BooleanSetting players;
    private final BooleanSetting invisible;
    private final BooleanSetting peacefulMobs;
    private final BooleanSetting mobs;

    private final GroupSetting rotation;
    private final ModeSetting rotationType;
    private final BooleanSetting clientLook;
    private final ModeSetting moveFix;

    private final GroupSetting combat;
    private final NumberSetting range;
    private final NumberSetting aimRange;
    private final NumberSetting elytraAimRange;
    private final BooleanSetting smartCrit;
    private final BooleanSetting sprintReset;
    private final BooleanSetting attackOnEating;
    private final BooleanSetting throughWalls;
    private final BooleanSetting raycast;
    private final BooleanSetting unpressShield;
    private final BooleanSetting breakShield;
    private final ModeSetting priority;

    private final PunchSpookyTimeRotation spookyTimeRots = new PunchSpookyTimeRotation();
    private final PunchIdealHitLogic idealHit = new PunchIdealHitLogic();

    private LivingEntity target;
    private RotationResult activeRotation = RotationResult.idle();
    private long nextAttackAt;
    private boolean sprintResetDone;
    private int sprintResetTicks;
    private int ticksToAttack;

    public PunchAuraModule() {
        super("KillAura", "Punch-main22 Aura.", Category.COMBAT);

        this.targets = add(new GroupSetting("Targets", true));
        this.players = this.targets.add(new BooleanSetting("Players", true));
        this.invisible = this.targets.add(new BooleanSetting("Invisible", true));
        this.peacefulMobs = this.targets.add(new BooleanSetting("Passive mobs", false));
        this.mobs = this.targets.add(new BooleanSetting("Mobs", true));

        this.rotation = add(new GroupSetting("Rotation", true));
        this.rotationType = this.rotation.add(new ModeSetting("Mode", "SpookyTime", "SpookyTime"));
        this.clientLook = this.rotation.add(new BooleanSetting("Client look", false));
        this.moveFix = this.rotation.add(new ModeSetting("Movement correction", "Free", "Free", "None"));

        this.combat = add(new GroupSetting("Combat", true));
        this.range = this.combat.add(new NumberSetting("Attack range", 3.0D, 0.0D, 6.0D, 0.05D));
        this.aimRange = this.combat.add(new NumberSetting("Aim range", 3.0D, 0.0D, 6.0D, 0.05D));
        this.elytraAimRange = this.combat.add(new NumberSetting("Elytra aim range", 50.0D, 10.0D, 100.0D, 0.05D));
        this.smartCrit = this.combat.add(new BooleanSetting("Smart criticals", false));
        this.sprintReset = this.combat.add(new BooleanSetting("Sprint reset", true));
        this.attackOnEating = this.combat.add(new BooleanSetting("No attack while using item", true));
        this.throughWalls = this.combat.add(new BooleanSetting("Through walls", true));
        this.raycast = this.combat.add(new BooleanSetting("Raycast", false));
        this.unpressShield = this.combat.add(new BooleanSetting("Release shield", false));
        this.breakShield = this.combat.add(new BooleanSetting("Break shield", true));
        this.priority = this.combat.add(new ModeSetting("Priority", "Distance", "Distance", "Health", "Angle", "None"));
    }

    @Override
    protected void onEnable() {
        this.resetState(MinecraftClient.getInstance().player);
    }

    @Override
    protected void onDisable() {
        this.target = null;
        this.resetState(MinecraftClient.getInstance().player);
    }

    public static boolean shouldSuppressSprint() {
        return suppressSprint;
    }

    public static boolean hasVisualRotation() {
        return visualRotation != null;
    }

    public static float visualYaw() {
        return visualRotation == null ? 0.0F : visualRotation.yaw();
    }

    public static float visualPitch() {
        return visualRotation == null ? 0.0F : visualRotation.pitch();
    }

    public LivingEntity target() {
        return this.target;
    }

    @Override
    protected void onPreTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (!canOperate(client, player)) {
            this.clearTarget(player);
            return;
        }

        this.updateTarget(client, player);
        this.activeRotation = this.spookyTimeRots.update(player, this.target);
        this.applyRotation(player, this.activeRotation);
        this.applyMoveFix(player);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (!canOperate(client, player)) {
            this.clearTarget(player);
            return;
        }

        if (this.target == null && PunchRotationController.instance().isRotating()) {
            this.clearTarget(player);
        }
        if (this.ticksToAttack > 0) {
            this.ticksToAttack--;
        }
        if (this.sprintResetDone) {
            this.sprintResetTicks++;
        }

        this.updateTarget(client, player);
        if (this.target == null || !this.shouldAttack(client, player)) {
            return;
        }
        if (this.attackOnEating.value() && player.isUsingItem()) {
            return;
        }

        if (this.sprintReset.value() && player.isSprinting() && !this.sprintResetDone) {
            this.releaseSprint(player);
            suppressSprint = true;
            this.sprintResetDone = true;
            this.sprintResetTicks = 0;
            return;
        }
        if (this.sprintReset.value() && this.sprintResetDone && this.sprintResetTicks < 1) {
            return;
        }

        this.attack(client, player, this.target);
        this.sprintResetDone = false;
        this.sprintResetTicks = 0;
        suppressSprint = false;
    }

    private void updateTarget(MinecraftClient client, ClientPlayerEntity player) {
        if (this.target != null && this.isValidTarget(player, this.target)) {
            return;
        }
        this.target = this.findTarget(client, player);
    }

    private LivingEntity findTarget(MinecraftClient client, ClientPlayerEntity player) {
        Comparator<LivingEntity> comparator = switch (this.priority.value()) {
            case "Distance" -> Comparator.comparingDouble(entity -> this.nearestPoint(player, entity).squaredDistanceTo(player.getEyePos()));
            case "Health" -> Comparator.comparingDouble(LivingEntity::getHealth);
            case "Angle" -> Comparator.comparingDouble(entity -> this.angleTo(player, entity));
            case "None" -> (first, second) -> 0;
            default -> throw new IllegalStateException("Unknown Aura priority: " + this.priority.value());
        };

        LivingEntity best = null;
        for (Entity entity : client.world.getEntities()) {
            if (entity instanceof LivingEntity living && this.isValidTarget(player, living)
                    && (best == null || comparator.compare(living, best) < 0)) {
                best = living;
            }
        }
        return best;
    }

    private boolean isValidTarget(ClientPlayerEntity player, LivingEntity entity) {
        if (entity == player || entity.isRemoved() || !entity.isAlive() || entity.getHealth() <= 0.0F
                || entity instanceof ArmorStandEntity) {
            return false;
        }
        if (!this.throughWalls.value() && !player.canSee(entity)) {
            return false;
        }
        if (player.getEyePos().distanceTo(this.nearestPoint(player, entity)) > this.maxAimRange(player)) {
            return false;
        }

        if (entity instanceof PlayerEntity targetPlayer) {
            return this.players.value() && !targetPlayer.isSpectator() && !targetPlayer.isCreative()
                && (this.invisible.value() || !targetPlayer.hasStatusEffect(StatusEffects.INVISIBILITY));
        }
        if (entity instanceof HostileEntity) {
            return this.mobs.value();
        }
        return entity instanceof PassiveEntity && this.peacefulMobs.value();
    }

    private boolean shouldAttack(MinecraftClient client, ClientPlayerEntity player) {
        if (this.target == null || System.currentTimeMillis() < this.nextAttackAt) {
            return false;
        }
        if (player.getAttackCooldownProgress(1.5F) < this.idealHit.attackCooldown(player)) {
            return false;
        }
        if (this.raycast.value() && !this.isRotationOnTarget(client, player, this.target, false)) {
            return false;
        }

        if (player.isGliding() && this.target.isGliding()) {
            return player.getEyePos().distanceTo(this.target.getBoundingBox().getCenter()) <= this.effectiveRange(player);
        }
        if (player.getEyePos().distanceTo(this.nearestPoint(player, this.target)) > this.effectiveRange(player)) {
            return false;
        }
        return this.idealHit.canCritical(client, player, this.target, this.smartCrit);
    }

    private void attack(MinecraftClient client, ClientPlayerEntity player, LivingEntity entity) {
        if (this.unpressShield.value() && player.isBlocking()) {
            client.interactionManager.stopUsingItem(player);
        }

        boolean attacked = entity instanceof PlayerEntity targetPlayer && targetPlayer.isBlocking() && this.breakShield.value()
            && this.shieldBreak(client, player, targetPlayer);
        if (!attacked) {
            client.interactionManager.attackEntity(player, entity);
        }
        player.swingHand(Hand.MAIN_HAND);
        this.spookyTimeRots.onAttack();
        this.nextAttackAt = System.currentTimeMillis() + ATTACK_DELAY_MS;
        this.ticksToAttack = 10;
    }

    private boolean shieldBreak(MinecraftClient client, ClientPlayerEntity player, PlayerEntity entity) {
        int hotbarSlot = this.findAxe(player, 0, 9);
        if (hotbarSlot >= 0) {
            this.attackWithHotbarAxe(client, player, entity, hotbarSlot);
            return true;
        }

        int inventorySlot = this.findAxe(player, 9, 36);
        if (inventorySlot < 0) {
            return false;
        }

        int selectedSlot = player.getInventory().selectedSlot;
        int containerSlot = inventorySlot;
        client.interactionManager.clickSlot(player.currentScreenHandler.syncId, containerSlot, selectedSlot, SlotActionType.SWAP, player);
        player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(player.currentScreenHandler.syncId));
        try {
            player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
            client.interactionManager.attackEntity(player, entity);
            return true;
        } finally {
            client.interactionManager.clickSlot(player.currentScreenHandler.syncId, containerSlot, selectedSlot, SlotActionType.SWAP, player);
            player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(player.currentScreenHandler.syncId));
            player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
        }
    }

    private void attackWithHotbarAxe(MinecraftClient client, ClientPlayerEntity player, PlayerEntity entity, int slot) {
        int previousSlot = player.getInventory().selectedSlot;
        if (slot != previousSlot) {
            player.getInventory().setSelectedSlot(slot);
            player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
        try {
            client.interactionManager.attackEntity(player, entity);
        } finally {
            if (slot != previousSlot) {
                player.getInventory().setSelectedSlot(previousSlot);
                player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(previousSlot));
            }
        }
    }

    private int findAxe(ClientPlayerEntity player, int start, int end) {
        for (int slot = start; slot < end; slot++) {
            if (player.getInventory().getStack(slot).getItem() instanceof AxeItem) {
                return slot;
            }
        }
        return -1;
    }

    private void applyRotation(ClientPlayerEntity player, RotationResult result) {
        if (!result.active()) {
            visualRotation = null;
            PunchRotationController.instance().stop();
            return;
        }

        visualRotation = result.rotation();
        PunchRotationController.instance().update(result, this.clientLook.value());
        PunchRotationController.instance().applyClientRotation(player);
    }

    private void applyMoveFix(ClientPlayerEntity player) {
        if (!"Free".equals(this.moveFix.value()) || player.input == null || this.activeRotation == null
                || !this.activeRotation.active() || player.isSneaking() || player.hasVehicle() || player.isGliding()
                || player.isSwimming() || player.isTouchingWater() || player.isInLava()) {
            return;
        }

        float forward = player.input.movementForward;
        float sideways = player.input.movementSideways;
        if (forward == 0.0F && sideways == 0.0F) {
            return;
        }

        double targetAngle = MathHelper.wrapDegrees(Math.toDegrees(direction(player.getYaw(), forward, sideways)));
        float bestForward = 0.0F;
        float bestSideways = 0.0F;
        float smallestDifference = Float.MAX_VALUE;
        for (float candidateForward = -1.0F; candidateForward <= 1.0F; candidateForward += 1.0F) {
            for (float candidateSideways = -1.0F; candidateSideways <= 1.0F; candidateSideways += 1.0F) {
                if (candidateForward == 0.0F && candidateSideways == 0.0F) {
                    continue;
                }
                double candidateAngle = MathHelper.wrapDegrees(Math.toDegrees(
                    direction(this.activeRotation.rotation().yaw(), candidateForward, candidateSideways)
                ));
                float difference = Math.abs(MathHelper.wrapDegrees((float) (targetAngle - candidateAngle)));
                if (difference < smallestDifference) {
                    smallestDifference = difference;
                    bestForward = candidateForward;
                    bestSideways = candidateSideways;
                }
            }
        }
        player.input.movementForward = bestForward;
        player.input.movementSideways = bestSideways;
    }

    private boolean isRotationOnTarget(MinecraftClient client, ClientPlayerEntity player, LivingEntity entity,
                                       boolean checkBlocks) {
        if (this.activeRotation == null || !this.activeRotation.active()) {
            return false;
        }
        Vec3d start = player.getEyePos();
        Rotation rotation = this.activeRotation.rotation();
        double reach = this.effectiveRange(player) * 2.0D;
        Vec3d end = start.add(Vec3d.fromPolar(rotation.pitch(), rotation.yaw()).multiply(reach));
        if (checkBlocks) {
            BlockHitResult hit = client.world.raycast(new RaycastContext(
                start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player
            ));
            if (hit.getType() != HitResult.Type.MISS) {
                end = hit.getPos();
            }
        }
        EntityHitResult hit = ProjectileUtil.raycast(
            player,
            start,
            end,
            player.getBoundingBox().expand(reach),
            candidate -> candidate != player && candidate.isAlive(),
            reach * reach
        );
        return hit != null && hit.getEntity() == entity;
    }

    private Vec3d nearestPoint(ClientPlayerEntity player, LivingEntity entity) {
        Vec3d eye = player.getEyePos();
        Box box = entity.getBoundingBox();
        return new Vec3d(
            MathHelper.clamp(eye.x, box.minX, box.maxX),
            MathHelper.clamp(eye.y, box.minY, box.maxY),
            MathHelper.clamp(eye.z, box.minZ, box.maxZ)
        );
    }

    private double angleTo(ClientPlayerEntity player, LivingEntity entity) {
        Vec3d delta = entity.getBoundingBox().getCenter().subtract(player.getEyePos());
        float yaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength()));
        return Math.abs(MathHelper.wrapDegrees(yaw - player.getYaw())) + Math.abs(MathHelper.wrapDegrees(pitch - player.getPitch()));
    }

    private double maxAimRange(ClientPlayerEntity player) {
        return player.isGliding() ? this.elytraAimRange.value() : this.effectiveRange(player) + this.aimRange.value();
    }

    private double effectiveRange(ClientPlayerEntity player) {
        return this.range.value();
    }

    private void releaseSprint(ClientPlayerEntity player) {
        player.setSprinting(false);
        player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
    }

    private void clearTarget(ClientPlayerEntity player) {
        this.target = null;
        this.activeRotation = this.spookyTimeRots.update(player, null);
        if (this.activeRotation.active()) {
            this.applyRotation(player, this.activeRotation);
        } else {
            visualRotation = null;
            PunchRotationController.instance().stop();
        }
        this.sprintResetDone = false;
        this.sprintResetTicks = 0;
        suppressSprint = false;
    }

    private void resetState(ClientPlayerEntity player) {
        this.nextAttackAt = 0L;
        this.sprintResetDone = false;
        this.sprintResetTicks = 0;
        this.ticksToAttack = 0;
        this.activeRotation = RotationResult.idle();
        suppressSprint = false;
        visualRotation = null;
        PunchRotationController.instance().stop();
        this.spookyTimeRots.reset(player);
        this.idealHit.reset();
    }

    private static boolean canOperate(MinecraftClient client, ClientPlayerEntity player) {
        return client.world != null && client.interactionManager != null && player != null && player.isAlive()
            && client.currentScreen == null;
    }

    private static double direction(float yaw, float forward, float sideways) {
        if (forward < 0.0F) {
            yaw += 180.0F;
        }
        float adjustedForward = forward < 0.0F ? -0.5F : forward > 0.0F ? 0.5F : 1.0F;
        if (sideways > 0.0F) {
            yaw -= 90.0F * adjustedForward;
        }
        if (sideways < 0.0F) {
            yaw += 90.0F * adjustedForward;
        }
        return Math.toRadians(yaw);
    }

    public record Rotation(float yaw, float pitch) {
    }

    record RotationResult(Rotation rotation, float yawSpeed, float pitchSpeed,
                          float yawReturnSpeed, float pitchReturnSpeed, boolean active) {
        static RotationResult idle() {
            return new RotationResult(new Rotation(0.0F, 0.0F), 0.0F, 0.0F, 0.0F, 0.0F, false);
        }
    }
}

