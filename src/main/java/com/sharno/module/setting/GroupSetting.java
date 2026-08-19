package com.sharno.module.setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/** A collapsible visual group for related settings in the ClickGUI. */
public final class GroupSetting extends Setting<Boolean> {

    private final List<Setting<?>> children = new ArrayList<>();
    private boolean expanded;

    public GroupSetting(String name, boolean expanded) {
        this(name, expanded, () -> true);
    }

    public GroupSetting(String name, boolean expanded, BooleanSupplier visibility) {
        super(name, expanded, visibility);
        this.expanded = expanded;
    }

    public <T extends Setting<?>> T add(T setting) {
        this.children.add(Objects.requireNonNull(setting, "setting"));
        return setting;
    }

    public List<Setting<?>> children() {
        return Collections.unmodifiableList(this.children);
    }

    public boolean expanded() {
        return this.expanded;
    }

    public void toggleExpanded() {
        this.expanded = !this.expanded;
        super.set(this.expanded);
    }
}
