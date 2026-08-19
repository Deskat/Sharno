package com.sharno.render.primitive;

import com.mojang.blaze3d.systems.RenderSystem;
import com.sharno.render.Renderer2D;
import com.sharno.render.builder.state.QuadColorState;
import com.sharno.render.builder.state.SizeState;
import com.sharno.render.resource.ResourceProvider;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;

/** Renders monochrome GUI icons with resolution-independent supersampling. */
public record IconTextureRenderer(
    SizeState size,
    QuadColorState color,
    float u,
    float v,
    float texWidth,
    float texHeight,
    int textureId
) implements Renderer2D {

    private static final ShaderProgramKey ICON_SHADER_KEY = new ShaderProgramKey(
        ResourceProvider.getShaderIdentifier("icon_texture"),
        VertexFormats.POSITION_TEXTURE_COLOR,
        Defines.EMPTY
    );

    @Override
    public void render(Matrix4f matrix, float x, float y, float z) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture(0, this.textureId);

        float width = this.size.width();
        float height = this.size.height();
        RenderSystem.setShader(ICON_SHADER_KEY);

        BufferBuilder builder = Tessellator.getInstance().begin(
            DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR
        );
        builder.vertex(matrix, x, y, z).texture(this.u, this.v).color(this.color.color1());
        builder.vertex(matrix, x, y + height, z)
            .texture(this.u, this.v + this.texHeight).color(this.color.color2());
        builder.vertex(matrix, x + width, y + height, z)
            .texture(this.u + this.texWidth, this.v + this.texHeight).color(this.color.color3());
        builder.vertex(matrix, x + width, y, z)
            .texture(this.u + this.texWidth, this.v).color(this.color.color4());
        BufferRenderer.drawWithGlobalProgram(builder.end());

        RenderSystem.setShaderTexture(0, 0);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
