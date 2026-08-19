package com.sharno.module.impl.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Direct adaptation of Punch-main22's SpookyTimeRots.  The original class
 * wrote its result into Punch's RotationStorage; this version returns the
 * exact same rotation/task values to Sharno's rotation controller instead.
 */
final class PunchSpookyTimeRotation {

    private static final long HOLD_MS = 50L;
    private static final long RETURN_MS = 500L;
    private static final float MAX_PITCH_DELTA = 18.0F;

    private LivingEntity trackedTarget;
    private float currentYaw;
    private float currentPitch;
    private float velocityYaw;
    private float velocityPitch;
    private float swayValue;
    private float swayTarget;
    private double aimPointX;
    private double aimPointY;
    private double aimPointZ;
    private double swayPhaseOffset;
    private int hitPhase;
    private int hitTimer;
    private float pitchBeforeHit;
    private long firstSeenTime;
    private int reactionMs;
    private boolean reactionComplete;
    private float lastSentYaw;
    private float lastSentPitch;
    private float smoothYaw;
    private float smoothPitch;
    private boolean lostTarget;
    private long lostTargetTime;
    private float holdYaw;
    private float holdPitch;
    private float naturalYaw;
    private float naturalPitch;
    private float previousPitch;
    private boolean focusRotation;

    void reset(ClientPlayerEntity player) {
        this.trackedTarget = null;
        this.velocityYaw = 0.0F;
        this.velocityPitch = 0.0F;
        this.aimPointX = 0.0D;
        this.aimPointY = 0.0D;
        this.aimPointZ = 0.0D;
        this.hitPhase = 0;
        this.hitTimer = 0;
        this.swayValue = 0.0F;
        this.swayTarget = 0.0F;
        this.swayPhaseOffset = Math.random() * 12_000.0D;
        this.lostTarget = false;
        this.lostTargetTime = 0L;
        this.reactionComplete = false;
        this.focusRotation = false;

        if (player == null) {
            this.currentYaw = 0.0F;
            this.currentPitch = 0.0F;
        } else {
            this.currentYaw = player.getYaw();
            this.currentPitch = player.getPitch();
        }
        this.lastSentYaw = this.currentYaw;
        this.lastSentPitch = this.currentPitch;
        this.smoothYaw = this.currentYaw;
        this.smoothPitch = this.currentPitch;
        this.previousPitch = this.currentPitch;
    }

    void onAttack() {
        this.hitPhase = 1;
        this.hitTimer = 0;
        this.pitchBeforeHit = this.currentPitch;
    }

    PunchAuraModule.RotationResult update(ClientPlayerEntity player, LivingEntity target) {
        if (player == null) {
            return PunchAuraModule.RotationResult.idle();
        }
        if (target == null) {
            return this.tickLostTarget();
        }

        this.lostTarget = false;
        if (this.trackedTarget != target) {
            this.beginTarget(player, target);
        }

        if (!this.reactionComplete) {
            long elapsed = System.currentTimeMillis() - this.firstSeenTime;
            if (elapsed < this.reactionMs) {
                float gcd = this.gcd();
                float yaw = this.lastSentYaw + ((float) Math.random() - 0.5F) * 0.22F;
                float pitch = MathHelper.clamp(this.lastSentPitch + ((float) Math.random() - 0.5F) * 0.14F, -89.0F, 89.0F);
                yaw -= (yaw - this.lastSentYaw) % gcd;
                pitch -= (pitch - this.lastSentPitch) % gcd;
                return this.send(yaw, pitch, 240.0F, 180.0F, 135.0F, 135.0F);
            }
            this.reactionComplete = true;
        }

        if (this.hitPhase > 0) {
            this.hitTimer++;
            if (this.hitPhase == 1) {
                float progress = MathHelper.clamp(this.hitTimer / 25.0F, 0.0F, 1.0F);
                this.currentPitch = MathHelper.lerp(accelCurve(progress), this.pitchBeforeHit, -89.0F);
                if (this.hitTimer >= 25) {
                    this.hitPhase = 2;
                    this.hitTimer = 0;
                }
            } else {
                float progress = MathHelper.clamp(this.hitTimer / 20.0F, 0.0F, 1.0F);
                this.currentPitch = MathHelper.lerp(smoothStep(progress), -89.0F, this.pitchBeforeHit);
                if (this.hitTimer >= 20) {
                    this.hitPhase = 0;
                    this.hitTimer = 0;
                }
            }

            this.previousPitch = this.currentPitch;
            float[] output = {this.currentYaw + this.sway(), MathHelper.clamp(this.currentPitch, -89.0F, 89.0F)};
            this.applyGcd(output);
            return this.send(output[0], output[1], 270.0F, 210.0F, 150.0F, 135.0F);
        }

        if (Math.random() < 0.015D) {
            this.pickAimPoint(target);
        }

        Vec3d targetVelocity = new Vec3d(
            target.getX() - target.prevX,
            target.getY() - target.prevY,
            target.getZ() - target.prevZ
        );
        Vec3d aim = target.getBoundingBox().getCenter().add(targetVelocity.multiply(2.0D))
            .add(this.aimPointX, this.aimPointY, this.aimPointZ);
        Vec3d direction = aim.subtract(player.getEyePos());
        float wantedYaw = MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0F);
        float wantedPitch = (float) -Math.toDegrees(Math.atan2(direction.y, direction.horizontalLength()));

        this.velocityYaw += MathHelper.wrapDegrees(wantedYaw - this.currentYaw) * 0.095F;
        this.velocityPitch += (wantedPitch - this.currentPitch) * 0.075F;
        this.velocityYaw = MathHelper.clamp(this.velocityYaw * 0.82F, -16.0F, 16.0F);
        this.velocityPitch = MathHelper.clamp(this.velocityPitch * 0.78F, -10.0F, 10.0F);
        this.currentYaw += this.velocityYaw;
        this.currentPitch += this.velocityPitch;
        this.currentPitch = MathHelper.clamp(this.currentPitch,
            this.previousPitch - MAX_PITCH_DELTA, this.previousPitch + MAX_PITCH_DELTA);
        this.previousPitch = this.currentPitch;

        float yawDelta = Math.abs(MathHelper.wrapDegrees(wantedYaw - this.currentYaw));
        float pitchDelta = Math.abs(wantedPitch - this.currentPitch);
        boolean hardAcquire = yawDelta > 70.0F || (yawDelta > 42.0F && player.squaredDistanceTo(target) < 9.0D);
        float yawSpeed = hardAcquire
            ? Math.max(255.0F, Math.min(480.0F, yawDelta * 3.75F))
            : (this.focusRotation ? 57.0F : 25.5F);
        float pitchSpeed = hardAcquire
            ? Math.max(144.0F, Math.min(285.0F, Math.max(48.0F, pitchDelta * 3.45F)))
            : (this.focusRotation ? 43.5F : 21.0F);
        float yawReturnSpeed = hardAcquire ? yawSpeed : (this.focusRotation ? 66.0F : 36.0F);
        float pitchReturnSpeed = hardAcquire ? pitchSpeed : (this.focusRotation ? 54.0F : 30.0F);

        float[] output = {this.currentYaw + this.sway(), MathHelper.clamp(this.currentPitch, -89.0F, 89.0F)};
        this.applyGcd(output);
        return this.send(output[0], output[1], yawSpeed, pitchSpeed, yawReturnSpeed, pitchReturnSpeed);
    }

    private PunchAuraModule.RotationResult tickLostTarget() {
        if (!this.lostTarget && this.trackedTarget != null) {
            this.lostTarget = true;
            this.lostTargetTime = System.currentTimeMillis();
            this.holdYaw = this.lastSentYaw;
            this.holdPitch = this.lastSentPitch;
            this.trackedTarget = null;
        }
        if (!this.lostTarget) {
            return PunchAuraModule.RotationResult.idle();
        }

        long elapsed = System.currentTimeMillis() - this.lostTargetTime;
        if (elapsed < HOLD_MS) {
            float[] output = {this.holdYaw, this.holdPitch};
            this.applyGcd(output);
            return this.send(output[0], output[1], 135.0F, 135.0F, 135.0F, 135.0F);
        }

        long returnElapsed = elapsed - HOLD_MS;
        if (returnElapsed < RETURN_MS) {
            float progress = returnElapsed / (float) RETURN_MS;
            float eased = smoothStep(progress);
            float yaw = this.holdYaw + MathHelper.wrapDegrees(this.naturalYaw - this.holdYaw) * eased;
            float pitch = MathHelper.clamp(this.holdPitch + (this.naturalPitch - this.holdPitch) * eased, -89.0F, 89.0F);
            float[] output = {yaw, pitch};
            this.applyGcd(output);
            return this.send(output[0], output[1], 105.0F, 90.0F, 105.0F, 90.0F);
        }

        this.lostTarget = false;
        return PunchAuraModule.RotationResult.idle();
    }

    private void beginTarget(ClientPlayerEntity player, LivingEntity target) {
        this.trackedTarget = target;
        this.currentYaw = player.getYaw();
        this.currentPitch = player.getPitch();
        this.lastSentYaw = this.currentYaw;
        this.lastSentPitch = this.currentPitch;
        this.smoothYaw = this.currentYaw;
        this.smoothPitch = this.currentPitch;
        this.previousPitch = this.currentPitch;
        this.velocityYaw = 0.0F;
        this.velocityPitch = 0.0F;
        this.naturalYaw = this.currentYaw;
        this.naturalPitch = this.currentPitch;
        this.pickAimPoint(target);
        this.hitPhase = 0;
        this.hitTimer = 0;
        this.swayPhaseOffset = Math.random() * 12_000.0D;
        this.reactionMs = this.computeReaction(this.measureAngle(player, target));
        this.firstSeenTime = System.currentTimeMillis();
        this.reactionComplete = false;
    }

    private PunchAuraModule.RotationResult send(float yaw, float pitch, float yawSpeed, float pitchSpeed,
                                                float yawReturnSpeed, float pitchReturnSpeed) {
        this.lastSentYaw = yaw;
        this.lastSentPitch = pitch;
        return new PunchAuraModule.RotationResult(
            new PunchAuraModule.Rotation(yaw, pitch), yawSpeed, pitchSpeed, yawReturnSpeed, pitchReturnSpeed, true
        );
    }

    private void applyGcd(float[] output) {
        float gcd = this.gcd();
        output[0] = this.lastSentYaw + Math.round((output[0] - this.lastSentYaw) / gcd) * gcd;
        output[1] = this.lastSentPitch + Math.round((output[1] - this.lastSentPitch) / gcd) * gcd;
    }

    private float gcd() {
        MinecraftClient client = MinecraftClient.getInstance();
        double sensitivity = client.options.getMouseSensitivity().getValue() * 0.6D + 0.2D;
        return (float) (sensitivity * sensitivity * sensitivity * 1.2D);
    }

    private float sway() {
        if (Math.random() < 0.025D) {
            this.swayTarget = ((float) Math.random() - 0.5F) * 1.25F;
        }
        this.swayValue += (this.swayTarget - this.swayValue) * 0.06F;
        long time = (long) ((System.currentTimeMillis() + (long) this.swayPhaseOffset) % 12_000L);
        return (float) (Math.sin((time / 1_200.0D) * Math.PI * 2.0D) * this.swayValue);
    }

    private void pickAimPoint(LivingEntity entity) {
        Box box = entity.getBoundingBox();
        this.aimPointX = (Math.random() - 0.5D) * (box.maxX - box.minX) * 0.12D;
        this.aimPointY = (Math.random() - 0.5D) * (box.maxY - box.minY) * 0.11D;
        this.aimPointZ = (Math.random() - 0.5D) * (box.maxZ - box.minZ) * 0.12D;
    }

    private float measureAngle(ClientPlayerEntity player, LivingEntity entity) {
        Vec3d delta = entity.getBoundingBox().getCenter().subtract(player.getEyePos());
        float yaw = (float) Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0F;
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalLength()));
        return Math.abs(MathHelper.wrapDegrees(yaw - player.getYaw())) + Math.abs(pitch - player.getPitch());
    }

    private int computeReaction(float angle) {
        if (angle > 130.0F) return 140 + (int) (Math.random() * 90.0D);
        if (angle > 70.0F) return 90 + (int) (Math.random() * 60.0D);
        if (angle > 30.0F) return 45 + (int) (Math.random() * 35.0D);
        return 12 + (int) (Math.random() * 20.0D);
    }

    private static float smoothStep(float value) {
        float clamped = MathHelper.clamp(value, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static float accelCurve(float value) {
        float clamped = MathHelper.clamp(value, 0.0F, 1.0F);
        return 1.0F - (1.0F - clamped) * (1.0F - clamped);
    }
}
