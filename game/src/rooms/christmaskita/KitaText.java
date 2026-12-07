package rooms.christmaskita;

import engine.language.Language;
import engine.language.Translation;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Central access to the localized Christmas Kita texts.
 *
 * <p>The server never sends finished sentences. Level properties and room code hand out transport
 * keys that {@link KitaTranslator} resolves on the rendering client, so two players can play in
 * different languages.
 */
public final class KitaText {

  /** Prefix transported to clients and resolved by {@link KitaTranslator}. */
  public static final String KEY_PREFIX = "christmasKita.";

  private static final Translation TEXT = new Translation("christmasKita");

  private KitaText() {}

  /**
   * Resolves a key in the current process language.
   *
   * @param key key relative to the {@code christmasKita} namespace
   * @param values optional {@code $1}, {@code $2}, ... arguments
   * @return localized text
   */
  public static String text(String key, Object... values) {
    return TEXT.text(key, values);
  }

  /**
   * Creates a transport key for a text the client resolves.
   *
   * @param key key relative to the {@code christmasKita} namespace
   * @param values optional arguments; they are encoded so that they cannot break the key
   * @return transport key
   */
  public static String key(String key, Object... values) {
    String fullKey = KEY_PREFIX + key;
    if (values.length == 0) return fullKey;
    String encodedValues =
        Stream.of(values)
            .map(String::valueOf)
            .map(KitaText::encode)
            .collect(Collectors.joining(","));
    return fullKey + "||" + encodedValues;
  }

  /**
   * Returns the text of a transport key in every language, e.g. to accept answers typed in any of
   * them.
   *
   * @param transportKey key as stored in the level, e.g. {@code christmasKita.level.x.answers}
   * @return the text of every language that has the key; the key itself if it is no room key
   */
  public static List<String> inAllLanguages(String transportKey) {
    if (!transportKey.startsWith(KEY_PREFIX)) return List.of(transportKey);
    String path = transportKey.substring(KEY_PREFIX.length());
    List<String> texts = new ArrayList<>();
    for (Language language : Language.values()) {
      String text = TEXT.lookup(language, path);
      if (text != null) texts.add(text);
    }
    return texts;
  }

  private static String encode(String value) {
    return Base64.getUrlEncoder()
        .withoutPadding()
        .encodeToString(value.getBytes(StandardCharsets.UTF_8));
  }
}
