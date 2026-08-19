package com.sharno.module.setting;

import java.util.function.BooleanSupplier;

/** ARGB color setting. */
public final class ColorSetting extends Setting<Integer> {

    public ColorSetting(String name, int argb) {
        super(name, argb);
    }

    public ColorSetting(String name, int argb, BooleanSupplier visibility) {
        super(name, argb, visibility);
    }
}
