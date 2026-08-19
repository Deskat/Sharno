package com.sharno.module.setting;

import java.util.function.BooleanSupplier;

public final class NumberSetting extends Setting<Double> {

    private final double minimum;
    private final double maximum;
    private final double step;

    public NumberSetting(String name, double value, double minimum, double maximum, double step) {
        this(name, value, minimum, maximum, step, () -> true);
    }

    public NumberSetting(String name, double value, double minimum, double maximum, double step,
                         BooleanSupplier visibility) {
        super(name, value, visibility);
        if (maximum <= minimum) {
            throw new IllegalArgumentException("maximum must be greater than minimum");
        }
        if (step <= 0.0) {
            throw new IllegalArgumentException("step must be positive");
        }
        this.minimum = minimum;
        this.maximum = maximum;
        this.step = step;
        this.set(value);
    }

    @Override
    public void set(Double value) {
        double clamped = Math.max(this.minimum, Math.min(this.maximum, value));
        double snapped = this.minimum + Math.round((clamped - this.minimum) / this.step) * this.step;
        super.set(Math.max(this.minimum, Math.min(this.maximum, snapped)));
    }

    public double minimum() {
        return this.minimum;
    }

    public double maximum() {
        return this.maximum;
    }

    public double step() {
        return this.step;
    }

    public double progress() {
        return (this.value() - this.minimum) / (this.maximum - this.minimum);
    }

    public void setProgress(double progress) {
        this.set(this.minimum + Math.max(0.0, Math.min(1.0, progress)) * (this.maximum - this.minimum));
    }
}
