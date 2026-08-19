package com.sharno.module.impl.render;

import com.sharno.mixin.SimpleOptionAccessor;
import com.sharno.module.Category;
import com.sharno.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

public final class FullbrightModule extends Module {
    // The vanilla slider validates gamma to [0, 1]. A larger lightmap gamma
    // is intentionally used here so blocks at light level zero are bright as
    // well, instead of merely reproducing the normal "100%" setting.
    private static final double FULLBRIGHT_GAMMA = 16.0D;

    private Double previousGamma;

    public FullbrightModule() {
        super("Fullbright", "Sets brightness to the maximum value.", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            SimpleOption<Double> gamma = client.options.getGamma();
            this.previousGamma = gamma.getValue();
            setUnchecked(gamma, FULLBRIGHT_GAMMA);
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null && this.previousGamma != null) {
            setUnchecked(client.options.getGamma(), this.previousGamma);
        }
        this.previousGamma = null;
    }

    @Override
    protected void onTick(MinecraftClient client) {
        if (client.options == null) {
            return;
        }

        SimpleOption<Double> gamma = client.options.getGamma();
        if (!gamma.getValue().equals(FULLBRIGHT_GAMMA)) {
            setUnchecked(gamma, FULLBRIGHT_GAMMA);
        }
    }

    @SuppressWarnings("unchecked")
    private static void setUnchecked(SimpleOption<Double> option, double value) {
        ((SimpleOptionAccessor<Double>) (Object) option).sharno$setValue(value);
    }
}
