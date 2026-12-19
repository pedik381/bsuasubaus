package betelgeise.hack.utils.font.api.msdf;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.systems.RenderSystem;
import betelgeise.hack.utils.IMinecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import betelgeise.hack.utils.ResourceUtil;
import com.google.gson.Gson;

public final class MsdfFont implements IMinecraft {
	private final String name;
	private final AbstractTexture texture;
	private final FontData.AtlasData atlas;
	private final FontData.MetricsData metrics;
	private final Map<Integer, MsdfGlyph> glyphs;
	private final Map<Integer, Map<Integer, Float>> kernings;
	private final int[] colorCode = new int[32];

	private MsdfFont(String name, AbstractTexture texture, FontData.AtlasData atlas, FontData.MetricsData metrics, Map<Integer, MsdfGlyph> glyphs, Map<Integer, Map<Integer, Float>> kernings) {
		this.name = name;
		this.texture = texture;
		this.atlas = atlas;
		this.metrics = metrics;
		this.glyphs = glyphs;
		this.kernings = kernings;
		this.setupMinecraftColorcodes();
	}

	public int getTextureId() {
		return this.texture.getId();
	}
	
	public void applyGlyphs(Matrix4f matrix, VertexConsumer consumer, String text, float size, float thickness, float spacing, float x, float y, float z, int color) {
		int prevChar = -1;
		for (int i = 0; i < text.length(); i++) {
			int _char = (int) text.charAt(i);
			if (String.valueOf((char)_char).equals("\u00a7")) {
				int colorIndex = "0123456789abcdefklmnor".indexOf(text.charAt(i + 1));
				if(colorIndex >= 0 && colorIndex < 32) {
					color = new Color(this.colorCode[colorIndex] >> 16 & 0xFF, this.colorCode[colorIndex] >> 8 & 0xFF, this.colorCode[colorIndex] & 0xFF, color >> 24 & 0xFF).hashCode();
				}
				i++;
				continue;
			}
			MsdfGlyph glyph = this.glyphs.get(_char);
			if (glyph == null) continue;
			Map<Integer, Float> kerning = this.kernings.get(prevChar);
			if (kerning != null) {
				x += kerning.getOrDefault(_char, 0.0f) * size;
			}
			x += glyph.apply(matrix, consumer, size, x, y, z, color) + thickness + spacing;
			prevChar = _char;
		}
	}
	
	public float getWidth(String text, float size) {
		int prevChar = -1;
		float width = 0.0f;
		for (int i = 0; i < text.length(); i++) {
			int _char = (int) text.charAt(i);
			if (String.valueOf((char)_char).equals("\u00a7")) {
				i++;
				continue;
			}
			MsdfGlyph glyph = this.glyphs.get(_char);
			if (glyph == null) continue;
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
	
	public FontData.AtlasData getAtlas() {
		return this.atlas;
	}
	
	public FontData.MetricsData getMetrics() {
		return this.metrics;
	}
	
	public static MsdfFont.Builder builder() {
		return new Builder();
	}
	
	public static class Builder {
		private String name = "?";
		private ResourceLocation dataIdentifer;
		private ResourceLocation atlasIdentifier;
		private String ttfPath = null;
		private float ttfSize = 32.0f;
		
		private Builder() {}
		
		public MsdfFont.Builder name(String name) {
			this.name = name;
			return this;
		}

		public MsdfFont.Builder fromPath(String path) {
			this.dataIdentifer = ResourceLocation.withDefaultNamespace(path + ".json");
			this.atlasIdentifier = ResourceLocation.withDefaultNamespace(path + ".png");
			return this;
		}

		public MsdfFont.Builder fromTtf(String path, float size) {
			this.ttfPath = path + ".ttf";
			this.ttfSize = size;
			return this;
		}
		
		public MsdfFont.Builder data(String dataFileName) {
			this.dataIdentifer = ResourceLocation.withDefaultNamespace(dataFileName + ".json");
			return this;
		}
		
		public MsdfFont.Builder atlas(String atlasFileName) {
			this.atlasIdentifier = ResourceLocation.withDefaultNamespace(atlasFileName + ".png");
			return this;
		}
		
		public MsdfFont build() {
			if (ttfPath != null) {
				return buildFromTtf();
			}
			FontData data = ResourceUtil.fromJsonToInstance(this.dataIdentifer, FontData.class);
			AbstractTexture texture = mc.getTextureManager().getTexture(this.atlasIdentifier);
			if (data == null) {
				throw new RuntimeException("Failed to read font data file: " + this.dataIdentifer.toString());
			}
			RenderSystem.recordRenderCall(() -> texture.setFilter(true, false));
			float aWidth = data.atlas().width();
			float aHeight = data.atlas().height();
			Map<Integer, MsdfGlyph> glyphs = data.glyphs().stream()
					.collect(Collectors.toMap(
							FontData.GlyphData::unicode,
							(glyphData) -> new MsdfGlyph(glyphData, aWidth, aHeight)
					));
			Map<Integer, Map<Integer, Float>> kernings = new HashMap<>();
			data.kernings().forEach((kerning) -> {
				Map<Integer, Float> map = kernings.computeIfAbsent(kerning.leftChar(), k -> new HashMap<>());
				map.put(kerning.rightChar(), kerning.advance());
			});
			return new MsdfFont(this.name, texture, data.atlas(), data.metrics(), glyphs, kernings);
		}

		private MsdfFont buildFromTtf() {
			try {
				InputStream stream = mc.getResourceManager().getResource(ResourceLocation.withDefaultNamespace(ttfPath)).get().open();
				Font font = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(ttfSize);
				
				int atlasSize = 1024;
				BufferedImage img = new BufferedImage(atlasSize, atlasSize, BufferedImage.TYPE_INT_ARGB);
				Graphics2D g = img.createGraphics();
				g.setFont(font);
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				FontMetrics fm = g.getFontMetrics();

				FontData data = new FontData();
				data.setAtlas(new FontData.AtlasData(0, atlasSize, atlasSize));
				data.setMetrics(new FontData.MetricsData((float)fm.getHeight() / ttfSize, (float)fm.getAscent() / ttfSize, (float)fm.getDescent() / ttfSize));
				data.setGlyphs(new ArrayList<>());
				data.setKernings(new ArrayList<>());

				int x = 2, y = 2;
				int h = fm.getHeight();

				List<Integer> unicodesToLoad = new ArrayList<>();				
				for (int i = 32; i < 1100; i++) {
					unicodesToLoad.add(i);
				}			
				for (int i = 0xE000; i < 0xF300; i++) {
					unicodesToLoad.add(i);
				}

				for (int i : unicodesToLoad) {
					char c = (char) i;
					if (!font.canDisplay(c)) continue;
					
					int w = fm.charWidth(c);
					if (w <= 0) w = 1;
					
					if (x + w >= atlasSize) {
						x = 2;
						y += h + 2;
					}
					
					if (y + h >= atlasSize) {
						break;
					}

					g.drawString(String.valueOf(c), x, y + fm.getAscent());

					FontData.GlyphData gd = new FontData.GlyphData();
					gd.setUnicode(i);
					gd.setAdvance((float)w / ttfSize);
					gd.setAtlasBounds(new FontData.BoundsData(x, y + h, x + w, y));
					gd.setPlaneBounds(new FontData.BoundsData(0, (float)fm.getAscent() / ttfSize, (float)w / ttfSize, -(float)fm.getDescent() / ttfSize));
					data.glyphs().add(gd);

					x += w + 2;
				}
				g.dispose();

				NativeImage nativeImage = new NativeImage(atlasSize, atlasSize, false);
				for(int cy = 0; cy < atlasSize; cy++) {
					for(int cx = 0; cx < atlasSize; cx++) {
						nativeImage.setPixel(cx, cy, img.getRGB(cx, cy));
					}
				}
				
				DynamicTexture dynamicTexture = new DynamicTexture(nativeImage);
				ResourceLocation loc = ResourceLocation.withDefaultNamespace("dynamic/font_" + name.toLowerCase() + "_" + (int)ttfSize);
				mc.getTextureManager().register(loc, dynamicTexture);
				AbstractTexture texture = mc.getTextureManager().getTexture(loc);

				float aWidth = data.atlas().width();
				float aHeight = data.atlas().height();
				Map<Integer, MsdfGlyph> glyphs = data.glyphs().stream()
						.collect(Collectors.toMap(
								FontData.GlyphData::unicode,
								(glyphData) -> new MsdfGlyph(glyphData, aWidth, aHeight)
						));
				Map<Integer, Map<Integer, Float>> kernings = new HashMap<>();
				return new MsdfFont(this.name, texture, data.atlas(), data.metrics(), glyphs, kernings);
			} catch (Exception e) {
				throw new RuntimeException("Failed to load TTF font: " + ttfPath, e);
			}
		}
	}

	private void setupMinecraftColorcodes() {
		for (int index = 0; index < 32; ++index) {
			int noClue = (index >> 3 & 1) * 85;
			int red = (index >> 2 & 1) * 170 + noClue;
			int green = (index >> 1 & 1) * 170 + noClue;
			int blue = (index >> 0 & 1) * 170 + noClue;
			if (index == 6) red += 85;
			if (index >= 16) {
				red /= 4;
				green /= 4;
				blue /= 4;
			}
			this.colorCode[index] = (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
		}
	}
}