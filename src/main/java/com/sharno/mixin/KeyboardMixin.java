package com.sharno.mixin;

import com.sharno.SharnoClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dispatches module key binds once per physical key press outside of screens. */
@Mixin(Keyboard.class)
public final class KeyboardMixin {

    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onKey", at = @At("TAIL"))
    private void sharno$handleModuleKey(long window, int keyCode, int scanCode, int action, int modifiers,
                                        CallbackInfo callbackInfo) {
        if (action == GLFW.GLFW_PRESS && this.client.currentScreen == null) {
            SharnoClient.modules().handleKeyPress(InputUtil.fromKeyCode(keyCode, scanCode));
        }
    }
}
