package com.sharno.module.impl.render;

import com.sharno.module.Category;
import com.sharno.module.Module;
import com.sharno.module.setting.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;

/** Shared entity filters used by visual target modules. */
public final class TargetsModule extends Module {

    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting villager = add(new BooleanSetting("Villager", true));
    private final BooleanSetting player = add(new BooleanSetting("Player", true));
    private final BooleanSetting invisibles = add(new BooleanSetting("Invisibles", false));

    public TargetsModule() {
        super("Targets", "Selects which entities visual modules can target.", Category.RENDER);
    }

    /** Targets is a settings holder; its filters apply while GlowESP is enabled. */
    public boolean matches(Entity entity, PlayerEntity localPlayer) {
        if (!entity.isAlive() || entity == localPlayer || (entity.isInvisible() && !this.invisibles.value())) {
            return false;
        }
        if (entity instanceof PlayerEntity) {
            return this.player.value();
        }
        if (entity instanceof VillagerEntity) {
            return this.villager.value();
        }
        return entity instanceof MobEntity && this.mobs.value();
    }
}
