package com.sharno.gui;

import com.sharno.render.builder.state.QuadColorState;
import com.sharno.render.builder.state.QuadRadiusState;
import com.sharno.render.builder.state.SizeState;
import com.sharno.render.primitive.BlurRenderer;
import com.sharno.render.primitive.RectangleRenderer;

final class ClickGuiTheme {

    static final int SIDEBAR = 0xFF0D0F11;
    static final int HEADER = SIDEBAR;
    static final int CONTENT = 0xFF080A0C;
    // Near-black separators keep the panels defined without the previous
    // light-grey outline around the window.
    static final int DIVIDER = 0xFF090B0D;
    static final int CARD = 0xFF11161A;
    static final int CARD_HOVER = 0xFF182027;
    static final int SELECTED = 0xD1282D32;
    // Search is part of the content surface, not a lighter header pill.
    static final int SEARCH = CONTENT;
    static final int ACCENT = 0xFF79BDE9;
    static final int ACCENT_DARK = 0xFF4F86A8;
    static final int TEXT = 0xFFF1F3F5;
    static final int MUTED = 0xFF9AA2AA;
    static final int DIM = 0xFF626A72;
    static final int TRACK = 0xFF34383D;
    static final int SWITCH_OFF = 0xFF454B51;

    private ClickGuiTheme() {
    }

    static RectangleRenderer rectangle(float width, float height, float radius, int color) {
        return rectangle(width, height, new QuadRadiusState(radius), color);
    }

    static RectangleRenderer rectangle(float width, float height, QuadRadiusState radius, int color) {
        return new RectangleRenderer(
            new SizeState(width, height),
            radius,
            new QuadColorState(color),
            1.0f
        );
    }

    static BlurRenderer blur(float width, float height, float radius, float blurRadius, int color) {
        return new BlurRenderer(
            new SizeState(width, height),
            new QuadRadiusState(radius),
            new QuadColorState(color),
            1.0f,
            blurRadius
        );
    }

}
