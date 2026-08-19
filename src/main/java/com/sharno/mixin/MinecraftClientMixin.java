package com.sharno.mixin;

import com.sharno.SharnoClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds selected GlowESP entities to vanilla's silhouette-outline render pass. */
@Mixin(MinecraftClient.class)
public final class MinecraftClientMixin {

    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void sharno$addGlowEspOutline(Entity entity, CallbackInfoReturnable<Boolean> callbackInfo) {
        if (SharnoClient.shouldGlowEspOutline(entity)) {
            callbackInfo.setReturnValue(true);
        }
    }
}
