package rooms.christmaskita;

import feature.utils.Translator;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Resolves Christmas Kita transport keys on the client that renders a text. */
public final class KitaTranslator extends Translator {

  private static final Pattern KEY_PATTERN =
      Pattern.compile(
          "christmasKita\\.[A-Za-z0-9_-]+(?:\\.[A-Za-z0-9_-]+)*(?:\\|\\|([A-Za-z0-9_,-]*))?");

  /** Creates the translator and registers the room's key namespace. */
  public KitaTranslator() {
    registerKey(KitaText.KEY_PREFIX);
  }

  /** Replaces every Christmas Kita key in a dialog, canvas or quest-log text. */
  @Override
  public String translate(String text) {
    if (text == null) return null;
    String result = text;
    // Arguments may themselves be keys, for example the text behind an advent calendar door.
    for (int pass = 0; pass < 3 && KEY_PATTERN.matcher(result).find(); pass++) {
      String next = replaceKeys(result);
      if (next.equals(result)) break;
      result = next;
    }
    return result;
  }

  private static String replaceKeys(String text) {
    Matcher matcher = KEY_PATTERN.matcher(text);
    StringBuilder translated = new StringBuilder();
    while (matcher.find()) {
      String[] parts = matcher.group().split("\\|\\|", 2);
      String path = parts[0].substring(KitaText.KEY_PREFIX.length());
      Object[] values = parts.length == 1 ? new Object[0] : decode(parts[1]);
      matcher.appendReplacement(translated, Matcher.quoteReplacement(KitaText.text(path, values)));
    }
    matcher.appendTail(translated);
    return translated.toString();
  }

  private static Object[] decode(String encodedValues) {
    if (encodedValues.isEmpty()) return new Object[0];
    String[] values = encodedValues.split(",", -1);
    Object[] decoded = new Object[values.length];
    for (int index = 0; index < values.length; index++) {
      try {
        decoded[index] =
            new String(Base64.getUrlDecoder().decode(values[index]), StandardCharsets.UTF_8);
      } catch (IllegalArgumentException malformed) {
        decoded[index] = values[index];
      }
    }
    return decoded;
  }
}
