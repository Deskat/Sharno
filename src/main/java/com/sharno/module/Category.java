package com.sharno.module;

/** Categories displayed by the ClickGUI. */
public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    PLAYER("Player"),
    MISC("Misc");

    private final String title;

    Category(String title) {
        this.title = title;
    }

    public String title() {
        return this.title;
    }
}
