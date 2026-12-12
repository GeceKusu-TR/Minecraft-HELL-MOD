package com.example.minecraftmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;

/** Applies the user's visible-text substitution without changing game data or numeric logic. */
public final class VisibleTextRules {
	private static final int REPLACEMENT_SYMBOL = 0x26E7;
	private static final FontDescription REPLACEMENT_FONT = new FontDescription.Resource(
		Identifier.fromNamespaceAndPath("minecraftmod", "replacement_symbol")
	);
	private static final int[] SPELLED_EIGHT = {'s', 'e', 'k', 'i', 'z'};

	private VisibleTextRules() {
	}

	public static String replace(String text) {
		if (text == null || text.indexOf('8') < 0 && !containsSpelledEight(text)) {
			return text;
		}

		int[] codePoints = text.codePoints().toArray();
		StringBuilder result = new StringBuilder(text.length());
		for (int i = 0; i < codePoints.length;) {
			int spelledEightEnd = codePoints[i] == '8' ? -1 : findSpelledEightEnd(codePoints, i);
			if (codePoints[i] == '8') {
				result.appendCodePoint(REPLACEMENT_SYMBOL);
				i++;
			} else if (spelledEightEnd >= 0) {
				result.appendCodePoint(REPLACEMENT_SYMBOL);
				i = spelledEightEnd;
			} else {
				result.appendCodePoint(codePoints[i++]);
			}
		}
		return result.toString();
	}

	public static FormattedCharSequence replace(FormattedCharSequence text) {
		if (text == null) {
			return null;
		}

		return sink -> {
			List<StyledCodePoint> codePoints = new ArrayList<>();
			text.accept((index, style, codePoint) -> {
				codePoints.add(new StyledCodePoint(index, style, codePoint));
				return true;
			});

			for (int i = 0; i < codePoints.size();) {
				StyledCodePoint current = codePoints.get(i);
				int spelledEightEnd = current.codePoint == '8' ? -1 : findSpelledEightEnd(codePoints, i);
				if (current.codePoint == '8') {
					if (!sink.accept(current.index, replacementStyle(current.style), REPLACEMENT_SYMBOL)) {
						return false;
					}
					i++;
				} else if (spelledEightEnd >= 0) {
					if (!sink.accept(current.index, replacementStyle(current.style), REPLACEMENT_SYMBOL)) {
						return false;
					}
					i = spelledEightEnd;
				} else {
					if (!sink.accept(current.index, current.style, current.codePoint)) {
						return false;
					}
					i++;
				}
			}
			return true;
		};
	}

	public static FormattedText replace(FormattedText text) {
		return text == null ? null : new VisibleFormattedText(text);
	}

	private static boolean containsSpelledEight(String text) {
		int[] codePoints = text.codePoints().toArray();
		for (int i = 0; i < codePoints.length; i++) {
			if (findSpelledEightEnd(codePoints, i) >= 0) {
				return true;
			}
		}
		return false;
	}

	private static int findSpelledEightEnd(int[] codePoints, int start) {
		int cursor = start;
		for (int letter = 0; letter < SPELLED_EIGHT.length; letter++) {
			if (cursor >= codePoints.length || normalizeTurkishLetter(codePoints[cursor]) != SPELLED_EIGHT[letter]) {
				return -1;
			}
			cursor++;
			if (letter < SPELLED_EIGHT.length - 1) {
				while (cursor < codePoints.length && isSpellingSeparator(codePoints[cursor])) {
					cursor++;
				}
			}
		}
		return cursor;
	}

	private static int findSpelledEightEnd(List<StyledCodePoint> codePoints, int start) {
		int cursor = start;
		for (int letter = 0; letter < SPELLED_EIGHT.length; letter++) {
			if (cursor >= codePoints.size() || normalizeTurkishLetter(codePoints.get(cursor).codePoint) != SPELLED_EIGHT[letter]) {
				return -1;
			}
			cursor++;
			if (letter < SPELLED_EIGHT.length - 1) {
				while (cursor < codePoints.size() && isSpellingSeparator(codePoints.get(cursor).codePoint)) {
					cursor++;
				}
			}
		}
		return cursor;
	}

	private static boolean isSpellingSeparator(int codePoint) {
		// Also skip spaces, punctuation, symbols, and invisible formatting characters between letters.
		return !Character.isLetterOrDigit(codePoint);
	}

	private static int normalizeTurkishLetter(int codePoint) {
		if (codePoint == 'I' || codePoint == 0x0130 || codePoint == 0x0131) {
			return 'i';
		}
		return Character.toLowerCase(codePoint);
	}

	private static Style replacementStyle(Style style) {
		return style.withFont(REPLACEMENT_FONT).withObfuscated(false);
	}

	private record StyledCodePoint(int index, Style style, int codePoint) {
	}

	private record StyledRun(Style style, String text) {
	}

	private static final class VisibleFormattedText implements FormattedText {
		private final FormattedText source;

		private VisibleFormattedText(FormattedText source) {
			this.source = source;
		}

		@Override
		public <T> Optional<T> visitUnbounded(ContentConsumer<T> consumer) {
			StringBuilder text = new StringBuilder();
			source.visitUnbounded(part -> {
				text.append(part);
				return Optional.empty();
			});
			return consumer.accept(VisibleTextRules.replace(text.toString()));
		}

		@Override
		public <T> Optional<T> visitUnbounded(StyledContentConsumer<T> consumer, Style parentStyle) {
			List<StyledCodePoint> codePoints = new ArrayList<>();
			source.visitUnbounded((style, part) -> {
				part.codePoints().forEach(codePoint -> codePoints.add(new StyledCodePoint(0, style, codePoint)));
				return Optional.empty();
			}, parentStyle);

			List<StyledRun> runs = new ArrayList<>();
			StringBuilder currentText = new StringBuilder();
			Style currentStyle = null;
			for (int i = 0; i < codePoints.size();) {
				StyledCodePoint current = codePoints.get(i);
				int spelledEightEnd = current.codePoint == '8' ? -1 : findSpelledEightEnd(codePoints, i);
				int codePoint;
				Style style;
				if (current.codePoint == '8') {
					codePoint = REPLACEMENT_SYMBOL;
					style = replacementStyle(current.style);
					i++;
				} else if (spelledEightEnd >= 0) {
					codePoint = REPLACEMENT_SYMBOL;
					style = replacementStyle(current.style);
					i = spelledEightEnd;
				} else {
					codePoint = current.codePoint;
					style = current.style;
					i++;
				}

				if (currentStyle != null && !currentStyle.equals(style)) {
					runs.add(new StyledRun(currentStyle, currentText.toString()));
					currentText.setLength(0);
				}
				currentStyle = style;
				currentText.appendCodePoint(codePoint);
			}

			if (currentStyle != null) {
				runs.add(new StyledRun(currentStyle, currentText.toString()));
			}

			for (StyledRun run : runs) {
				Optional<T> result = consumer.accept(run.style, run.text);
				if (result.isPresent()) {
					return result;
				}
			}
			return Optional.empty();
		}
	}
}
