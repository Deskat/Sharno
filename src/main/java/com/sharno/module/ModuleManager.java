package com.sharno.module;

import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Runtime registry used as the single data source for the ClickGUI. */
public final class ModuleManager {

    private final List<Module> modules = new ArrayList<>();

    public <T extends Module> T register(T module) {
        Objects.requireNonNull(module, "module");
        if (this.modules.stream().anyMatch(existing -> existing.name().equalsIgnoreCase(module.name()))) {
            throw new IllegalArgumentException("A module named '" + module.name() + "' is already registered");
        }

        this.modules.add(module);
        return module;
    }

    public List<Module> modules() {
        return Collections.unmodifiableList(this.modules);
    }

    public List<Module> in(Category category) {
        return this.modules.stream().filter(module -> module.category() == category).toList();
    }

    /** Toggles every module assigned to the pressed key. */
    public boolean handleKeyPress(InputUtil.Key key) {
        boolean handled = false;
        for (Module module : this.modules) {
            if (module.matchesKey(key)) {
                module.toggle();
                handled = true;
            }
        }
        return handled;
    }
}
