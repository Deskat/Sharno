package com.sharno.module.setting;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(String name, String value, String... modes) {
        this(name, value, () -> true, modes);
    }

    public ModeSetting(String name, String value, BooleanSupplier visibility, String... modes) {
        super(name, value, visibility);
        if (modes.length == 0) {
            throw new IllegalArgumentException("At least one mode is required");
        }
        this.modes = List.copyOf(Arrays.asList(modes));
        if (!this.modes.contains(value)) {
            throw new IllegalArgumentException("Default value must be one of the supplied modes");
        }
    }

    @Override
    public void set(String value) {
        Objects.requireNonNull(value, "value");
        if (!this.modes.contains(value)) {
            throw new IllegalArgumentException("Unknown mode: " + value);
        }
        super.set(value);
    }

    public List<String> modes() {
        return this.modes;
    }

    public void next() {
        int index = this.modes.indexOf(this.value());
        this.set(this.modes.get((index + 1) % this.modes.size()));
    }
}
