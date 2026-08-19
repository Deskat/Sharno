package com.sharno.module.impl.render;

import com.sharno.module.Category;
import com.sharno.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Enables the vanilla entity silhouette-outline pass for entities selected in
 * the separate Targets module.  The actual model outline is hooked through a
 * mixin, so it precisely follows each entity instead of drawing a box.
 */
public final class GlowEspModule extends Module {

    public GlowEspModule() {
        super("GlowESP", "Draws an entity-shaped glow outline on targets.", Category.RENDER);
    }

    public boolean matches(Entity entity, PlayerEntity localPlayer, TargetsModule targets) {
        return this.enabled() && targets != null && targets.matches(entity, localPlayer);
    }
}
