package com.sharno.module.setting;

import java.util.function.BooleanSupplier;

public final class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, boolean value) {
        super(name, value);
    }

    public BooleanSetting(String name, boolean value, BooleanSupplier visibility) {
        super(name, value, visibility);
    }

    public void toggle() {
        this.set(!this.value());
    }
}
