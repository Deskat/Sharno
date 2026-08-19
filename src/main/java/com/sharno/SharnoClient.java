package com.sharno;

import com.sharno.gui.ClickGuiScreen;
import com.sharno.module.ModuleManager;
import com.sharno.module.impl.combat.PunchAuraModule;
import com.sharno.module.impl.movement.SprintModule;
import com.sharno.module.impl.render.ClickGuiModule;
import com.sharno.module.impl.render.FullbrightModule;
import com.sharno.module.impl.render.GlowEspModule;
import com.sharno.module.impl.render.TargetsModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public final class SharnoClient implements ClientModInitializer {

    private static final ModuleManager MODULES = new ModuleManager();
    private static KeyBinding clickGuiKey;
    private static ClickGuiModule clickGuiModule;
    private static GlowEspModule glowEspModule;
    private static TargetsModule targetsModule;

    @Override
    public void onInitializeClient() {
        MODULES.register(new PunchAuraModule());
        MODULES.register(new SprintModule());
        MODULES.register(new FullbrightModule());
        targetsModule = MODULES.register(new TargetsModule());
        glowEspModule = MODULES.register(new GlowEspModule());
        clickGuiModule = MODULES.register(new ClickGuiModule());

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sharno.clickgui",
                InputUtil.Type.KEYSYM,
                InputUtil.GLFW_KEY_RIGHT_SHIFT,
                "category.sharno"
        ));

        ClientTickEvents.START_CLIENT_TICK.register(client ->
                MODULES.modules().forEach(module -> module.preTick(client))
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            MODULES.modules().forEach(module -> module.tick(client));

            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen instanceof ClickGuiScreen) {
                    client.currentScreen.close();
                } else if (client.currentScreen == null) {
                    client.setScreen(new ClickGuiScreen());
                }
            }
        });

        Sharno.LOGGER.info("Sharno client initialized");
    }

    public static ModuleManager modules() {
        return MODULES;
    }

    public static ClickGuiModule clickGuiModule() {
        return clickGuiModule;
    }

    public static GlowEspModule glowEspModule() {
        return glowEspModule;
    }

    public static boolean shouldGlowEspOutline(Entity entity) {
        PlayerEntity player = net.minecraft.client.MinecraftClient.getInstance().player;
        return player != null && glowEspModule != null && glowEspModule.matches(entity, player, targetsModule);
    }
}