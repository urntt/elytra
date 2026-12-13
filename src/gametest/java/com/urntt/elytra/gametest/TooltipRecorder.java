package com.urntt.elytra.gametest;

import org.jspecify.annotations.Nullable;

/**
 * The last tooltip vanilla drew, recorded by the test mod's {@code GuiGraphicsExtractorMixin}. It is written and read on
 * the client thread.
 */
public final class TooltipRecorder {
	/** The background vanilla draws around a tooltip's text, in GUI pixels on every side. */
	private static final int PADDING = 3;

	private static @Nullable Frame last;

	private TooltipRecorder() {
	}

	/** Records a tooltip whose text vanilla places at ({@code textX}, {@code textY}). */
	public static void record(final int textX, final int textY, final int textWidth, final int textHeight,
			final int lines, final int screenWidth, final int screenHeight) {
		last = new Frame(textX - PADDING, textY - PADDING, textWidth + 2 * PADDING, textHeight + 2 * PADDING, lines,
				screenWidth, screenHeight);
	}

	static void clear() {
		last = null;
	}

	static @Nullable Frame last() {
		return last;
	}

	/** A tooltip's visible frame, its text plus the background around it, on a screen of the given GUI size. */
	record Frame(int x, int y, int width, int height, int lines, int screenWidth, int screenHeight) {
		boolean fitsOnScreen() {
			return this.x >= 0 && this.y >= 0 && this.x + this.width <= this.screenWidth
					&& this.y + this.height <= this.screenHeight;
		}
	}
}
