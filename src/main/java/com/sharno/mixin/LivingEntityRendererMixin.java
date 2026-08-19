package com.sharno.mixin;

import com.sharno.module.impl.combat.PunchAuraModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mirrors the ported Punch Aura packet rotation in the local third-person model. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(
        method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
        at = @At("TAIL")
    )
    private void sharno$renderPacketRotation(
            LivingEntity entity,
            LivingEntityRenderState state,
            float tickDelta,
            CallbackInfo callbackInfo
    ) {
        if (entity != MinecraftClient.getInstance().player || !PunchAuraModule.hasVisualRotation()) {
            return;
        }

        state.yawDegrees = MathHelper.wrapDegrees(PunchAuraModule.visualYaw() - state.bodyYaw);
        state.pitch = PunchAuraModule.visualPitch();
    }
}
