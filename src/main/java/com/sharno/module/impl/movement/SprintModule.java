package com.sharno.module.impl.movement;

import com.sharno.module.Category;
import com.sharno.module.Module;
import com.sharno.module.impl.combat.PunchAuraModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class SprintModule extends Module {
    public SprintModule() {
        super("Sprint", "Automatically keeps sprint active while moving.", Category.MOVEMENT);
    }

    @Override
    protected void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || player.input == null) {
            return;
        }

        if (!PunchAuraModule.shouldSuppressSprint() && canSprint(player) && !player.isSprinting()) {
            player.setSprinting(true);
        }
    }

    private boolean canSprint(ClientPlayerEntity player) {
        return player.input.hasForwardMovement()
            && !player.isSneaking()
            && !player.isUsingItem()
            && !player.isGliding()
            && !player.isSwimming()
            && !player.isSubmergedInWater()
            && !player.horizontalCollision
            && (player.getHungerManager().getFoodLevel() > 6 || player.isCreative());
    }
}
