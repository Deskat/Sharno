package com.sharno.module;

import com.sharno.module.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base class for a client module. Settings registered through {@link #add(Setting)}
 * are picked up by the ClickGUI automatically.
 */
public abstract class Module {

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private InputUtil.Key keyBind = InputUtil.UNKNOWN_KEY;

    protected Module(String name, String description, Category category) {
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.category = Objects.requireNonNull(category, "category");
    }

    protected final <T extends Setting<?>> T add(T setting) {
        this.settings.add(Objects.requireNonNull(setting, "setting"));
        return setting;
    }

    public final String name() {
        return this.name;
    }

    public final String description() {
        return this.description;
    }

    public final Category category() {
        return this.category;
    }

    public final List<Setting<?>> settings() {
        return Collections.unmodifiableList(this.settings);
    }

    public final boolean enabled() {
        return this.enabled;
    }

    /** The optional key that toggles this module while no screen is open. */
    public final InputUtil.Key keyBind() {
        return this.keyBind;
    }

    public final boolean hasKeyBind() {
        return this.keyBind != InputUtil.UNKNOWN_KEY;
    }

    public final void setKeyBind(InputUtil.Key keyBind) {
        this.keyBind = Objects.requireNonNull(keyBind, "keyBind");
    }

    public final void clearKeyBind() {
        this.keyBind = InputUtil.UNKNOWN_KEY;
    }

    public final boolean matchesKey(InputUtil.Key key) {
        return this.hasKeyBind() && this.keyBind.equals(key);
    }

    public final void toggle() {
        this.setEnabled(!this.enabled);
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return;
        }

        this.enabled = enabled;
        if (enabled) {
            this.onEnable();
        } else {
            this.onDisable();
        }
    }

    public final void tick(MinecraftClient client) {
        if (this.enabled) {
            this.onTick(client);
        }
    }

    /**
     * Runs at the beginning of the client tick, before the local player sends
     * its normal movement update. Modules that need a view change to be seen
     * by the server before an action can use this phase.
     */
    public final void preTick(MinecraftClient client) {
        if (this.enabled) {
            this.onPreTick(client);
        }
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    protected void onPreTick(MinecraftClient client) {
    }

    protected void onTick(MinecraftClient client) {
    }
}
