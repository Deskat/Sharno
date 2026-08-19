package com.sharno.module.impl.combat;

import net.minecraft.util.math.MathHelper;

/**
 * Sharno equivalent of Punch-main22 RotationStorage. It owns the active
 * server rotation and exposes it to the outgoing movement-packet hook.
 */
public final class PunchRotationController {

    private static final PunchRotationController INSTANCE = new PunchRotationController();

    private PunchAuraModule.Rotation targetRotation;
    private float yawSpeed;
    private float pitchSpeed;
    private float yawReturnSpeed;
    private float pitchReturnSpeed;
    private boolean rotating;
    private boolean clientRotation;

    private PunchRotationController() {
    }

    public static PunchRotationController instance() {
        return INSTANCE;
    }

    public void update(PunchAuraModule.RotationResult result, boolean clientRotation) {
        if (result == null || !result.active()) {
            return;
        }
        this.targetRotation = result.rotation();
        this.yawSpeed = result.yawSpeed();
        this.pitchSpeed = result.pitchSpeed();
        this.yawReturnSpeed = result.yawReturnSpeed();
        this.pitchReturnSpeed = result.pitchReturnSpeed();
        this.rotating = true;
        this.clientRotation = clientRotation;
    }

    public PunchAuraModule.Rotation rotationForPacket(float fallbackYaw, float fallbackPitch) {
        if (!this.rotating || this.targetRotation == null) {
            return new PunchAuraModule.Rotation(fallbackYaw, fallbackPitch);
        }
        return this.targetRotation;
    }

    public boolean isRotating() {
        return this.rotating && this.targetRotation != null;
    }

    public boolean isClientRotation() {
        return this.clientRotation;
    }

    public PunchAuraModule.Rotation targetRotation() {
        return this.targetRotation;
    }

    public void stop() {
        this.targetRotation = null;
        this.yawSpeed = 0.0F;
        this.pitchSpeed = 0.0F;
        this.yawReturnSpeed = 0.0F;
        this.pitchReturnSpeed = 0.0F;
        this.rotating = false;
        this.clientRotation = false;
    }

    public void applyClientRotation(net.minecraft.client.network.ClientPlayerEntity player) {
        if (!this.isRotating() || !this.clientRotation || player == null) {
            return;
        }
        player.setYaw(this.targetRotation.yaw());
        player.setPitch(MathHelper.clamp(this.targetRotation.pitch(), -90.0F, 90.0F));
        player.setHeadYaw(this.targetRotation.yaw());
        player.setBodyYaw(this.targetRotation.yaw());
    }
}
