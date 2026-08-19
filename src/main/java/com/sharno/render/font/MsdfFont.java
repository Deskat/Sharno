package com.sharno.render.font;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;

import com.sharno.Sharno;
import com.sharno.render.font.FontData.AtlasData;
import com.sharno.render.font.FontData.GlyphData;
import com.sharno.render.font.FontData.MetricsData;
import com.sharno.render.resource.ResourceProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;

public final class MsdfFont {

	private final String name;
	private final AbstractTexture texture;
	private final AtlasData atlas;
	private final MetricsData metrics;
	private final Map<Integer, MsdfGlyph> glyphs;
	private final Map<Integer, Map<Integer, Float>> kernings;

	private MsdfFont(String name, AbstractTexture texture, AtlasData atlas, MetricsData metrics, Map<Integer, MsdfGlyph> glyphs, Map<Integer, Map<Integer, Float>> kernings) {
		this.name = name;
		this.texture = texture;
		this.atlas = atlas;
		this.metrics = metrics;
		this.glyphs = glyphs;
		this.kernings = kernings;
	}

	public int getTextureId() {
		return this.texture.getGlId();
	}

	public void applyGlyphs(Matrix4f matrix, VertexConsumer consumer, String text, float size, float thickness, float spacing, float x, float y, float z, int color) {
		int prevChar = -1;
		for (int i = 0; i < text.length(); i++) {
			int _char = (int) text.charAt(i);
			MsdfGlyph glyph = this.glyphs.get(_char);

			if (glyph == null) continue;

			Map<Integer, Float> kerning = this.kernings.get(prevChar);
			if (kerning != null) {
				x += kerning.getOrDefault(_char, 0.0f) * size;
			}

			if (glyph.isDrawable()) {
				glyph.apply(matrix, consumer, size, x, y, z, color);
			}
			x += glyph.getWidth(size) + thickness + spacing;
			prevChar = _char;
		}
	}

	/** Returns whether rendering this text will emit at least one glyph quad. */
	public boolean hasRenderableGlyph(String text) {
		if (text == null || text.isEmpty()) {
			return false;
		}
		for (int i = 0; i < text.length(); i++) {
			MsdfGlyph glyph = this.glyphs.get((int) text.charAt(i));
			if (glyph != null && glyph.isDrawable()) {
				return true;
			}
		}
		return false;
	}

	/** Returns whether every character can be represented by this font atlas. */
	public boolean canRender(String text) {
		if (text == null) {
			return false;
		}
		for (int i = 0; i < text.length(); i++) {
			if (!this.glyphs.containsKey((int) text.charAt(i))) {
				return false;
			}
		}
		return true;
	}

	public float getWidth(String text, float size) {
		int prevChar = -1;
		float width = 0.0f;
		for (int i = 0; i < text.length(); i++) {
			int _char = (int) text.charAt(i);
			MsdfGlyph glyph = this.glyphs.get(_char);

			if (glyph == null)
				continue;

			Map<Integer, Float> kerning = this.kernings.get(prevChar);
			if (kerning != null) {
				width += kerning.getOrDefault(_char, 0.0f) * size;
			}

			width += glyph.getWidth(size);
			prevChar = _char;
		}

		return width;
	}

	public String getName() {
		return this.name;
	}

	public AtlasData getAtlas() {
		return this.atlas;
	}

	public MetricsData getMetrics() {
		return this.metrics;
	}

	public static MsdfFont.Builder builder() {
		return new Builder();
	}

	public static class Builder {

		private String name = "?";
		private Identifier dataIdentifier;
		private Identifier atlasIdentifier;

		private Builder() {}

		public MsdfFont.Builder name(String name) {
			this.name = name;
			return this;
		}

		public MsdfFont.Builder data(String dataFileName) {
			this.dataIdentifier = Identifier.of(Sharno.MOD_ID, "fonts/" + dataFileName + ".json");
			return this;
		}

		public MsdfFont.Builder atlas(String atlasFileName) {
			this.atlasIdentifier = Identifier.of(Sharno.MOD_ID, "fonts/" + atlasFileName + ".png");
			return this;
		}

		public MsdfFont build() {
			FontData data = ResourceProvider.fromJsonToInstance(this.dataIdentifier, FontData.class);
			AbstractTexture texture = MinecraftClient.getInstance().getTextureManager().getTexture(this.atlasIdentifier);

			if (data == null) {
				throw new RuntimeException("Failed to read font data file: " + this.dataIdentifier.toString() +
						"; Are you sure this is json file? Try to check the correctness of its syntax.");
			}

			RenderSystem.recordRenderCall(() -> texture.setFilter(true, false));

			float aWidth = data.atlas().width();
			float aHeight = data.atlas().height();
			Map<Integer, MsdfGlyph> glyphs = data.glyphs().stream()
					.collect(Collectors.<GlyphData, Integer, MsdfGlyph>toMap(
							(glyphData) -> glyphData.unicode(),
							(glyphData) -> new MsdfGlyph(glyphData, aWidth, aHeight)
					));

			Map<Integer, Map<Integer, Float>> kernings = new HashMap<>();
			if (data.kernings() != null) {
				data.kernings().forEach((kerning) -> {
					Map<Integer, Float> map = kernings.get(kerning.leftChar());
					if (map == null) {
						map = new HashMap<>();
						kernings.put(kerning.leftChar(), map);
					}

					map.put(kerning.rightChar(), kerning.advance());
				});
			}

			return new MsdfFont(this.name, texture, data.atlas(), data.metrics(), glyphs, kernings);
		}

	}

}
