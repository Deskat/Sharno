package com.sharno.render;

import com.sharno.render.builder.impl.BlurBuilder;
import com.sharno.render.builder.impl.BorderBuilder;
import com.sharno.render.builder.impl.RectangleBuilder;
import com.sharno.render.builder.impl.TextBuilder;
import com.sharno.render.builder.impl.TextureBuilder;

public final class Render2D {

    private Render2D() {
    }

    public static RectangleBuilder rectangle() {
        return new RectangleBuilder();
    }

    public static BorderBuilder border() {
        return new BorderBuilder();
    }

    public static TextureBuilder texture() {
        return new TextureBuilder();
    }

    public static TextBuilder text() {
        return new TextBuilder();
    }

    public static BlurBuilder blur() {
        return new BlurBuilder();
    }
}
