package com.sharno.mixin;

import com.sharno.module.impl.combat.PunchAuraModule;
import com.sharno.module.impl.combat.PunchRotationController;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies Punch's active rotation to outgoing movement packets. */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {

    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void sharno$sendAuraRotation(CallbackInfo callbackInfo) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        PunchRotationController controller = PunchRotationController.instance();
        if (!controller.isRotating() || !PunchAuraModule.hasVisualRotation()) {
            return;
        }

        PunchAuraModule.Rotation rotation = controller.rotationForPacket(player.getYaw(), player.getPitch());
        ClientPlayNetworkHandler networkHandler = player.networkHandler;
        ClientCommonNetworkHandlerAccessor accessor = (ClientCommonNetworkHandlerAccessor) networkHandler;
        accessor.sharno$getConnection().send(new PlayerMoveC2SPacket.LookAndOnGround(
            rotation.yaw(), rotation.pitch(), player.isOnGround(), player.horizontalCollision
        ));
    }
}
