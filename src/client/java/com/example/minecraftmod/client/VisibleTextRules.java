package com.example.minecraftmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.text.Normalizer;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;

/** Applies visible-text substitutions without changing game data or numeric logic. */
public final class VisibleTextRules {
	private static final int REPLACEMENT_SYMBOL = 0x26E7;
	private static final FontDescription REPLACEMENT_FONT = new FontDescription.Resource(
		Identifier.fromNamespaceAndPath("minecraftmod", "replacement_symbol")
	);
	private static final int[] SPELLED_EIGHT = {'s', 'e', 'k', 'i', 'z'};

	private VisibleTextRules() {
	}

	public static String replace(String text) {
		if (text == null) {
			return text;
		}
		text = translateToEnglish(text);
		if (text.indexOf('8') < 0 && !containsSpelledEight(text)) {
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

			StringBuilder rawText = new StringBuilder(codePoints.size());
			for (StyledCodePoint codePoint : codePoints) {
				rawText.appendCodePoint(codePoint.codePoint);
			}
			String translatedText = replace(rawText.toString());
			if (!translatedText.equals(rawText.toString())) {
				Style style = codePoints.isEmpty() ? Style.EMPTY : codePoints.get(0).style;
				int index = codePoints.isEmpty() ? 0 : codePoints.get(0).index;
				for (int codePoint : translatedText.codePoints().toArray()) {
					if (!sink.accept(index, style, codePoint)) {
						return false;
					}
				}
				return true;
			}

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

	private static String translateToEnglish(String text) {
		if (!CreditsLanguageState.isEnglish() || text.isEmpty()) {
			return text;
		}

		return text
			.replace("Oyunu ilk defa oyna ve ghastlara dikkat et", "Play the game for the first time and watch out for ghasts")
			.replace("Ben sana dikkat et demiştim..", "I told you to be careful..")
			.replace("Bir Ghast seni hedef alsın ve sen ölmeden kurtul", "Let a Ghast target you and escape without dying")
			.replace("Gerçek Hayatta Böyle", "This Happens in Real Life")
			.replace("Herhangi bir kürekle bir toprağı kır ve pişman ol", "Break dirt with any shovel and regret it")
			.replace("Nether ilk defa gir. Dünyaya hoş geldin.", "Enter the Nether for the first time. Welcome to the world.")
			.replace("Ender incisi nerede..?", "Where is the Ender Pearl..?")
			.replace("Ender incisi için başka yöntemler ara", "Find another way to get an Ender Pearl")
			.replace("Mühendisten ne istedin?", "What did you ask the engineer?")
			.replace("Katiller ender incisi alamaz. başka yöntemler bul", "Killers cannot get Ender Pearls. Find another way.")
			.replace("Şimdi wither zamanı", "It is Wither time")
			.replace("3 Wither kafası elde et ve ondan 12 ender incisi al.", "Obtain 3 Wither skulls and get 12 Ender Pearls from it.")
			.replace("Bu kadar kolay değil", "It is not that easy")
			.replace("Bir wither doğur ve CEHENNEMİ YAŞA", "Summon a Wither and LIVE THROUGH HELL")
			.replace("Sen BİR CANAVARSIN", "YOU ARE A MONSTER")
			.replace("Bir wither öldür ve hayatını sorgula", "Kill a Wither and question your life")
			.replace("Fener mi? Vergiye bağlandı.", "A beacon? It has been taxed.")
			.replace("Nether Yıldızı'nı End Geçidi vergisine teslim et", "Hand over a Nether Star as the End Portal tax")
			.replace("Okudum ve Kabul Ediyorum", "I Have Read and Accept")
			.replace("End kullanım koşullarını kabul et", "Accept the End terms of use")
			.replace("Bağlantı kesildi.", "Connection lost.")
			.replace("Portalın ortasına Nether Yıldızı atınız..", "Throw a Nether Star into the center of the portal..")
			.replace("End Geçidi başlatılıyor...", "Starting End Portal...")
			.replace("Windows güncellemeleri yapılandırılıyor...", "Configuring Windows updates...")
			.replace("Sunucuya bağlanılıyor...", "Connecting to server...")
			.replace("Sinyal gücü:", "Signal strength:")
			.replace("Portal açıldı.", "Portal opened.")
			.replace("END GEÇİŞ BELGESİ", "END PASS")
			.replace("Portal: Kale #", "Portal: Fortress #")
			.replace("Nether Yıldızı:", "Nether Star:")
			.replace("İade: Yok", "Refund: None")
			.replace("Zorunlu kitap için envanterde boş yer açın.", "Make room in your inventory for the required book.")
			.replace("Sözleşme kitabı için envanterde boş yer açın.", "Make room in your inventory for the terms book.")
			.replace("Lütfen sözleşmenin tamamını okuyunuz.", "Please read the entire agreement.")
			.replace("Kabul Ediyorum", "I Accept")
			.replace("Geri Dönüş çubuğu teslimattan sonra kendini feshetti.", "The Return Stick dissolved after delivery.")
			.replace("Geri Dönüş çubuğu kalan can:", "Return Stick durability:")
			.replace("Garanti süresi doldu.", "The warranty has expired.")
			.replace("Too Expensive! yerine vergi alındı.", "A tax was charged instead of Too Expensive!")
			.replace("GPS sinyali kayboldu.", "GPS signal lost.")
			.replace("200 metre sonra sağa dönün.", "Turn right in 200 meters.")
			.replace("Rota yeniden hesaplanıyor...", "Recalculating route...")
			.replace("Mümkün olduğunda U dönüşü yapın.", "Make a U-turn when possible.")
			.replace("Uyumak için çok soğuk.", "It is too cold to sleep.")
			.replace("OKSİJEN YETERSİZ!", "INSUFFICIENT OXYGEN!")
			.replace("KRİTİK OKSİJEN YETERSİZLİĞİ!!", "CRITICAL OXYGEN DEPRIVATION!!")
			.replace("OKSİJEN YOK!!!", "NO OXYGEN!!!")
			.replace("Süre doldu. Dünya artık seyirlik.", "Time is up. The world is now for viewing only.")
			.replace("Kalan Süre:", "Time Remaining:")
			.replace("Geri sayım", "Countdown")
			.replace("Yerel oyun ", "Local game ")
			.replace(" bağlantı noktasından sunuluyor", " hosted on port")
			.replace("kk88ff oyuna katıldı", "kk88ff joined the game")
			.replace("Bu komut yalnızca oyuncu tarafından kullanılabilir.", "This command can only be used by a player.")
			.replace("End önizlemesi için modun istemcide de kurulu olması gerekir.", "The mod must also be installed on the client for the End preview.")
			.replace("End sonu önizlemesi açıldı; dünya tamamlanmış sayılmaz.", "The End preview opened; the world is not marked as completed.");
	}

	private static int findSpelledEightEnd(int[] codePoints, int start) {
		int cursor = start;
		for (int letter = 0; letter < SPELLED_EIGHT.length; letter++) {
			if (cursor >= codePoints.length || normalizeForSpelledEight(codePoints[cursor]) != SPELLED_EIGHT[letter]) {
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
			if (cursor >= codePoints.size() || normalizeForSpelledEight(codePoints.get(cursor).codePoint) != SPELLED_EIGHT[letter]) {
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

	private static int normalizeForSpelledEight(int codePoint) {
		if (codePoint >= 'a' && codePoint <= 'z') {
			return codePoint;
		}
		if (codePoint >= 'A' && codePoint <= 'Z') {
			return codePoint + ('a' - 'A');
		}

		String decomposed = Normalizer.normalize(new String(Character.toChars(codePoint)), Normalizer.Form.NFKD);
		int normalizedLetter = -1;
		for (int offset = 0; offset < decomposed.length();) {
			int candidate = decomposed.codePointAt(offset);
			offset += Character.charCount(candidate);
			int type = Character.getType(candidate);
			if (type == Character.NON_SPACING_MARK
				|| type == Character.COMBINING_SPACING_MARK
				|| type == Character.ENCLOSING_MARK) {
				continue;
			}
			if (normalizedLetter >= 0) {
				return mapConfusableLetter(Character.toLowerCase(codePoint));
			}
			normalizedLetter = Character.toLowerCase(candidate);
		}

		if (normalizedLetter < 0) {
			return codePoint;
		}
		if (normalizedLetter == 0x0131) {
			normalizedLetter = 'i';
		}
		return mapConfusableLetter(normalizedLetter);
	}

	private static int mapConfusableLetter(int codePoint) {
		return switch (codePoint) {
			case 0x0455, 0x03C2, 0x03C3 -> 's'; // Cyrillic dze and Greek sigma variants.
			case 0x0435, 0x03B5, 0x03F5, 0x03F6 -> 'e';
			case 0x043A, 0x03BA -> 'k';
			case 0x0456, 0x03B9 -> 'i';
			case 0x0437, 0x03B6 -> 'z';
			default -> codePoint;
		};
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
				part = translateToEnglish(part);
				// End-poem lines use legacy section-sign formatting (for example §a).
				// Parse those codes before splitting the text so a replacement glyph
				// cannot reset the active colour for the rest of the line.
				StringDecomposer.iterateFormatted(part, style, (index, formattedStyle, codePoint) -> {
					codePoints.add(new StyledCodePoint(index, formattedStyle, codePoint));
					return true;
				});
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
