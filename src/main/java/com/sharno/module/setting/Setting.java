package com.sharno.module.setting;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {

    private final String name;
    private final BooleanSupplier visibility;
    private T value;

    protected Setting(String name, T value) {
        this(name, value, () -> true);
    }

    protected Setting(String name, T value, BooleanSupplier visibility) {
        this.name = Objects.requireNonNull(name, "name");
        this.value = Objects.requireNonNull(value, "value");
        this.visibility = Objects.requireNonNull(visibility, "visibility");
    }

    public final String name() {
        return this.name;
    }

    public final T value() {
        return this.value;
    }

    public void set(T value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public final boolean visible() {
        return this.visibility.getAsBoolean();
    }
}
