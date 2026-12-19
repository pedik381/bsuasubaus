package betelgeise.hack.utils.font.api.msdf;

import java.util.List;
import com.google.gson.annotations.SerializedName;

public final class FontData {
	private AtlasData atlas;
	private MetricsData metrics;
	private List<GlyphData> glyphs;
	@SerializedName("kerning")
	private List<KerningData> kernings;

	public AtlasData atlas() { return this.atlas; }
	public MetricsData metrics() { return this.metrics; }
	public List<GlyphData> glyphs() { return this.glyphs; }
	public List<KerningData> kernings() { return this.kernings; }

	public void setAtlas(AtlasData atlas) { this.atlas = atlas; }
	public void setMetrics(MetricsData metrics) { this.metrics = metrics; }
	public void setGlyphs(List<GlyphData> glyphs) { this.glyphs = glyphs; }
	public void setKernings(List<KerningData> kernings) { this.kernings = kernings; }
	
	public static final class AtlasData {
		@SerializedName("distanceRange")
		private float range;
		private float width;
		private float height;

		public AtlasData(float range, float width, float height) {
			this.range = range; this.width = width; this.height = height;
		}
		public float range() { return this.range; }
		public float width() { return this.width; }
		public float height() { return this.height; }
	}
	
	public static final class MetricsData {
		private float lineHeight;
		private float ascender;
		private float descender;

		public MetricsData(float lineHeight, float ascender, float descender) {
			this.lineHeight = lineHeight; this.ascender = ascender; this.descender = descender;
		}
		public float lineHeight() { return this.lineHeight; }
		public float ascender() { return this.ascender; }
		public float descender() { return this.descender; }
		public float baselineHeight() { return this.lineHeight + this.descender; }
	}
	
	public static final class GlyphData {
		private int unicode;
		private float advance;
		private BoundsData planeBounds;
		private BoundsData atlasBounds;

		public int unicode() { return this.unicode; }
		public float advance() { return this.advance; }
		public BoundsData planeBounds() { return this.planeBounds; }
		public BoundsData atlasBounds() { return this.atlasBounds; }

		public void setUnicode(int unicode) { this.unicode = unicode; }
		public void setAdvance(float advance) { this.advance = advance; }
		public void setPlaneBounds(BoundsData planeBounds) { this.planeBounds = planeBounds; }
		public void setAtlasBounds(BoundsData atlasBounds) { this.atlasBounds = atlasBounds; }
	}
	
	public static final class BoundsData {
		private float left;
		private float top;
		private float right;
		private float bottom;

		public BoundsData(float left, float top, float right, float bottom) {
			this.left = left; this.top = top; this.right = right; this.bottom = bottom;
		}
		public float left() { return this.left; }
		public float top() { return this.top; }
		public float right() { return this.right; }
		public float bottom() { return this.bottom; }
	}
	
	public static final class KerningData {
		@SerializedName("unicode1")
		private int leftChar;
		@SerializedName("unicode2")
		private int rightChar;
		private float advance;

		public int leftChar() { return this.leftChar; }
		public int rightChar() { return this.rightChar; }
		public float advance() { return this.advance; }
	}
}