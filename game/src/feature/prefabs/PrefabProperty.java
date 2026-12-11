package feature.prefabs;

import com.badlogic.gdx.graphics.Color;
import engine.utils.Point;
import engine.utils.Vector2;
import engine.utils.components.draw.shader.AbstractShader;
import feature.entities.deco.Deco;
import feature.prefabs.shaders.PrefabShader;
import feature.prefabs.shaders.PrefabShaders;
import feature.prefabs.shaders.ShaderParameters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Typed, editor-readable property definition for a prefab.
 *
 * @param <T> decoded Java value type
 */
public abstract class PrefabProperty<T> {

  /** Value of an {@link #optionalDecoration} property without a decoration. */
  public static final String NO_DECORATION = "none";

  private static final ObjectMapper MAPPER = new ObjectMapper();
  private static final Point ZERO_POINT = new Point(0f, 0f);

  private final String key;
  private final String displayName;
  private final PrefabPropertyType type;
  private final T defaultValue;
  private Predicate<Map<String, JsonNode>> visibility = values -> true;
  private String description;

  protected PrefabProperty(
      String key, String displayName, PrefabPropertyType type, T defaultValue) {
    this.key = requireText(key, "key");
    this.displayName = requireText(displayName, "displayName");
    this.type = Objects.requireNonNull(type, "type");
    this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
  }

  /**
   * Returns the stable serialized property key.
   *
   * @return property key
   */
  public final String key() {
    return key;
  }

  /**
   * Returns the label for generated editor controls.
   *
   * @return display label
   */
  public final String displayName() {
    return displayName;
  }

  /**
   * Returns the type used to choose an editor control.
   *
   * @return property type
   */
  public final PrefabPropertyType type() {
    return type;
  }

  /**
   * Returns the default used for new or omitted properties.
   *
   * @return default value
   */
  public final T defaultValue() {
    return defaultValue;
  }

  /**
   * Returns the visual offset used for this property's editor feedback point.
   *
   * @return editor feedback offset, or zero for non-point properties
   */
  public Point editorFeedbackOffset() {
    return ZERO_POINT;
  }

  /**
   * Decodes and validates a serialized value.
   *
   * @param node JSON property value
   * @return typed value
   */
  public abstract T decode(JsonNode node);

  /**
   * Encodes a typed value.
   *
   * @param mapper JSON mapper
   * @param value typed value
   * @return JSON property value
   */
  public abstract JsonNode encode(ObjectMapper mapper, T value);

  /**
   * Reads this property from an instance.
   *
   * @param instance prefab instance
   * @return decoded value or the property default when omitted
   */
  public final T get(PrefabInstance instance) {
    return get(instance.properties());
  }

  /**
   * Reads this property from a serialized property map.
   *
   * @param values serialized property values keyed by property key
   * @return decoded value or the property default when omitted
   */
  public final T get(Map<String, JsonNode> values) {
    JsonNode value = values.get(key);
    return value == null ? defaultValue : decode(value);
  }

  /**
   * Makes this property only visible in generated editor controls and previews while the given
   * condition holds.
   *
   * <p>Hidden properties are still serialized and keep their values. The condition receives the
   * serialized values of the property's siblings, so it can be evaluated with {@link #get(Map)} of
   * other properties.
   *
   * @param condition visibility condition evaluated against the sibling property values
   * @return this property for chaining
   */
  public final PrefabProperty<T> visibleWhen(Predicate<Map<String, JsonNode>> condition) {
    this.visibility = Objects.requireNonNull(condition, "condition");
    return this;
  }

  /**
   * Adds a description, which the editor shows in a tooltip next to the name of the property, e.g.
   * how to write its value.
   *
   * @param text the description
   * @return this property for chaining
   */
  public final PrefabProperty<T> describedAs(String text) {
    this.description = requireText(text, "description");
    return this;
  }

  /**
   * Returns the description of this property, see {@link #describedAs}.
   *
   * @return the description, empty if there is none
   */
  public final Optional<String> description() {
    return Optional.ofNullable(description);
  }

  /**
   * Returns whether this property is currently shown for the given sibling property values.
   *
   * @param values serialized sibling property values
   * @return true if generated editor controls and previews should include this property
   */
  public final boolean isVisible(Map<String, JsonNode> values) {
    return visibility.test(values);
  }

  /**
   * Returns whether this property is currently shown for the given instance.
   *
   * @param instance prefab instance
   * @return true if generated editor controls and previews should include this property
   */
  public final boolean isVisible(PrefabInstance instance) {
    return isVisible(instance.properties());
  }

  /**
   * Creates an updated prefab instance containing a typed property value.
   *
   * <p>This is the mutation hook used by generated editor controls.
   *
   * @param instance source instance
   * @param value new typed value
   * @return updated immutable instance
   */
  public final PrefabInstance set(PrefabInstance instance, T value) {
    return instance.withProperty(key, encode(MAPPER, value));
  }

  /**
   * Returns a normalized JSON representation of the supplied node.
   *
   * @param mapper JSON mapper
   * @param node supplied value, or null to use the default
   * @return normalized serialized value
   */
  public final JsonNode normalize(ObjectMapper mapper, JsonNode node) {
    return encode(mapper, node == null ? defaultValue : decode(node));
  }

  /**
   * Creates a string or asset-path property.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @param validator value validator
   * @return string property descriptor
   */
  public static PrefabProperty<String> string(
      String key, String displayName, String defaultValue, Predicate<String> validator) {
    return text(key, displayName, PrefabPropertyType.STRING, defaultValue, validator);
  }

  /**
   * Creates a property naming an image by its asset path, e.g. {@code images/map.png}. The editor
   * shows the image and picks it from the game's and the level's own images.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default image path
   * @return image property descriptor
   */
  public static PrefabProperty<String> image(String key, String displayName, String defaultValue) {
    return text(
        key, displayName, PrefabPropertyType.IMAGE, defaultValue, value -> !value.isBlank());
  }

  /**
   * Creates a property naming an image by its asset path, or none: an empty value, the default.
   *
   * @param key serialized key
   * @param displayName editor label
   * @return image property descriptor
   */
  public static PrefabProperty<String> optionalImage(String key, String displayName) {
    return text(key, displayName, PrefabPropertyType.IMAGE, "", value -> true);
  }

  private static PrefabProperty<String> text(
      String key,
      String displayName,
      PrefabPropertyType type,
      String defaultValue,
      Predicate<String> validator) {
    Objects.requireNonNull(validator, "validator");
    return new PrefabProperty<>(key, displayName, type, defaultValue) {
      @Override
      public String decode(JsonNode node) {
        if (!node.isTextual()) throw invalid(key, "must be a string");
        String value = node.asText();
        if (!validator.test(value)) throw invalid(key, "contains an invalid value");
        return value;
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, String value) {
        if (!validator.test(value)) throw invalid(key, "contains an invalid value");
        return mapper.getNodeFactory().textNode(value);
      }
    };
  }

  /**
   * Creates a bounded integer property.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @param minimum minimum accepted value
   * @param maximum maximum accepted value
   * @return integer property descriptor
   */
  public static PrefabProperty<Integer> integer(
      String key, String displayName, int defaultValue, int minimum, int maximum) {
    if (minimum > maximum) throw new IllegalArgumentException("minimum must not exceed maximum");
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.INTEGER, defaultValue) {
      @Override
      public Integer decode(JsonNode node) {
        if (!node.isIntegralNumber() || !node.canConvertToInt()) {
          throw invalid(key, "must be an integer");
        }
        return validate(node.intValue());
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Integer value) {
        return mapper.getNodeFactory().numberNode(validate(value));
      }

      @Override
      public Optional<Number> minimum() {
        return Optional.of(minimum);
      }

      @Override
      public Optional<Number> maximum() {
        return Optional.of(maximum);
      }

      private int validate(int value) {
        if (value < minimum || value > maximum) {
          throw invalid(key, "must be between " + minimum + " and " + maximum);
        }
        return value;
      }
    };
  }

  /**
   * Creates a bounded finite float property.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @param minimum minimum accepted value
   * @param maximum maximum accepted value
   * @return float property descriptor
   */
  public static PrefabProperty<Float> floating(
      String key, String displayName, float defaultValue, float minimum, float maximum) {
    if (!Float.isFinite(minimum) || !Float.isFinite(maximum) || minimum > maximum) {
      throw new IllegalArgumentException("invalid float property bounds");
    }
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.FLOAT, defaultValue) {
      @Override
      public Float decode(JsonNode node) {
        if (!node.isNumber()) throw invalid(key, "must be a number");
        return validate(node.floatValue());
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Float value) {
        return mapper.getNodeFactory().numberNode(validate(value));
      }

      @Override
      public Optional<Number> minimum() {
        return Optional.of(minimum);
      }

      @Override
      public Optional<Number> maximum() {
        return Optional.of(maximum);
      }

      private float validate(float value) {
        if (!Float.isFinite(value) || value < minimum || value > maximum) {
          throw invalid(key, "must be finite and between " + minimum + " and " + maximum);
        }
        return value;
      }
    };
  }

  /**
   * Creates a numeric slider property using the default range of zero to one and continuous
   * precision.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @return slider property descriptor
   */
  public static PrefabProperty<Float> numberSlider(
      String key, String displayName, float defaultValue) {
    return numberSlider(key, displayName, defaultValue, 0f, 1f, 0f);
  }

  /**
   * Creates a bounded finite float property intended to be edited with a slider.
   *
   * <p>Values are anchored to {@code minimum} when quantized. The maximum is also a valid endpoint
   * even when it is not an exact multiple of {@code step}.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value (clamped and quantized to the slider range)
   * @param minimum minimum slider value
   * @param maximum maximum slider value
   * @param step quantization step, or zero for continuous values
   * @return slider property descriptor
   */
  public static PrefabProperty<Float> numberSlider(
      String key,
      String displayName,
      float defaultValue,
      float minimum,
      float maximum,
      float step) {
    if (!Float.isFinite(minimum)
        || !Float.isFinite(maximum)
        || !Float.isFinite(step)
        || minimum > maximum
        || step < 0f) {
      throw new IllegalArgumentException("invalid number slider bounds or step");
    }
    if (!Float.isFinite(defaultValue)) {
      throw new IllegalArgumentException("number slider default must be finite");
    }
    float normalizedDefault =
        quantize(clamp(defaultValue, minimum, maximum), minimum, maximum, step);
    return new PrefabProperty<>(
        key, displayName, PrefabPropertyType.NUMBER_SLIDER, normalizedDefault) {
      @Override
      public Float decode(JsonNode node) {
        if (!node.isNumber()) throw invalid(key, "must be a number");
        float value = node.floatValue();
        if (!Float.isFinite(value) || value < minimum || value > maximum) {
          throw invalid(key, "must be finite and between " + minimum + " and " + maximum);
        }
        // Quantization is the one intentional normalization performed on loaded values.
        return quantize(value, minimum, maximum, step);
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Float value) {
        if (value == null || !Float.isFinite(value)) {
          throw invalid(key, "must be finite");
        }
        return mapper
            .getNodeFactory()
            .numberNode(quantize(clamp(value, minimum, maximum), minimum, maximum, step));
      }

      @Override
      public Optional<Number> minimum() {
        return Optional.of(minimum);
      }

      @Override
      public Optional<Number> maximum() {
        return Optional.of(maximum);
      }

      @Override
      public Optional<Number> step() {
        return Optional.of(step);
      }
    };
  }

  private static float clamp(float value, float minimum, float maximum) {
    return Math.max(minimum, Math.min(maximum, value));
  }

  private static float quantize(float value, float minimum, float maximum, float step) {
    if (step == 0f || minimum == maximum) return value;

    double offset = (double) value - minimum;
    double stepCount = Math.floor(offset / step + 0.5d);
    double quantized = (double) minimum + stepCount * step;
    // Include maximum as a terminal stop when the range is not divisible by step.
    quantized = Math.max(minimum, Math.min(maximum, quantized));
    double toMaximum = Math.abs((double) maximum - value);
    double toQuantized = Math.abs(quantized - value);
    if (toMaximum < toQuantized) return maximum;
    return (float) quantized;
  }

  /**
   * Creates a boolean property.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @return boolean property descriptor
   */
  public static PrefabProperty<Boolean> bool(String key, String displayName, boolean defaultValue) {
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.BOOLEAN, defaultValue) {
      @Override
      public Boolean decode(JsonNode node) {
        if (!node.isBoolean()) throw invalid(key, "must be a boolean");
        return node.booleanValue();
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Boolean value) {
        return mapper.getNodeFactory().booleanNode(value);
      }
    };
  }

  /**
   * Creates typed settings for an image puzzle prefab.
   *
   * <p>The JSON object contains {@code pieceCount}, a signed 64-bit {@code seed}, and a {@code
   * pieces} array. Each piece entry contains a world {@code position} point, a {@code destination}
   * of {@code "world-item"}, {@code "chest"}, or {@code "deco-inventory"}, and an optional {@code
   * deco} enum name used for deco inventories.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default puzzle settings
   * @return image puzzle settings property descriptor
   */
  public static PrefabProperty<ImagePuzzleSettings> imagePuzzleSettings(
      String key, String displayName, ImagePuzzleSettings defaultValue) {
    Objects.requireNonNull(defaultValue, "defaultValue");
    return new PrefabProperty<>(
        key, displayName, PrefabPropertyType.IMAGE_PUZZLE_SETTINGS, defaultValue) {
      @Override
      public ImagePuzzleSettings decode(JsonNode node) {
        if (node == null
            || !node.isObject()
            || node.size() != 3
            || !node.has("pieceCount")
            || !node.has("seed")
            || !node.has("pieces")) {
          throw invalid(key, "must contain pieceCount, seed, and pieces");
        }
        JsonNode countNode = node.get("pieceCount");
        JsonNode seedNode = node.get("seed");
        JsonNode piecesNode = node.get("pieces");
        if (!countNode.isIntegralNumber() || !countNode.canConvertToInt()) {
          throw invalid(key, "pieceCount must be a 32-bit integer");
        }
        if (!seedNode.isIntegralNumber() || !seedNode.canConvertToLong()) {
          throw invalid(key, "seed must be a 64-bit integer");
        }
        int pieceCount = countNode.intValue();
        if (pieceCount < 2) throw invalid(key, "pieceCount must be at least 2");
        if (!piecesNode.isArray() || piecesNode.size() != pieceCount) {
          throw invalid(key, "pieces must contain exactly pieceCount entries");
        }

        List<PuzzlePiecePlacement> pieces = new ArrayList<>(piecesNode.size());
        piecesNode.forEach(piece -> pieces.add(decodePlacement(piece)));
        try {
          return new ImagePuzzleSettings(pieceCount, seedNode.longValue(), pieces);
        } catch (IllegalArgumentException exception) {
          throw invalid(key, "has invalid puzzle settings: " + exception.getMessage());
        }
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, ImagePuzzleSettings value) {
        if (value == null) throw invalid(key, "must not be null");
        ImagePuzzleSettings settings;
        try {
          settings = new ImagePuzzleSettings(value.pieceCount(), value.seed(), value.pieces());
        } catch (IllegalArgumentException exception) {
          throw invalid(key, "has invalid puzzle settings: " + exception.getMessage());
        }
        ObjectNode node = mapper.createObjectNode();
        node.put("pieceCount", settings.pieceCount());
        node.put("seed", settings.seed());
        var pieces = node.putArray("pieces");
        for (PuzzlePiecePlacement placement : settings.pieces()) {
          ObjectNode piece = pieces.addObject();
          piece.set("position", encodePoint(mapper, placement.position()));
          piece.put("destination", placement.destination().id());
          piece.put("deco", placement.deco().name());
        }
        return node;
      }

      private PuzzlePiecePlacement decodePlacement(JsonNode node) {
        if (node == null
            || !node.isObject()
            || node.size() < 2
            || node.size() > 3
            || !node.has("position")
            || !node.has("destination")
            || (node.size() == 3 && !node.has("deco"))
            || !node.get("destination").isTextual()) {
          throw invalid(key, "each piece must contain a position and destination");
        }
        try {
          var decoNode = node.get("deco");
          if (decoNode != null && !decoNode.isTextual()) {
            throw invalid(key, "piece deco must be a Deco enum name");
          }
          Deco deco = decoNode == null ? Deco.BookshelfLarge : Deco.valueOf(decoNode.asText());
          return new PuzzlePiecePlacement(
              decodePoint(node.get("position"), key),
              PuzzlePiecePlacement.Destination.fromId(node.get("destination").asText()),
              deco);
        } catch (IllegalArgumentException exception) {
          throw invalid(key, "contains an invalid piece placement: " + exception.getMessage());
        }
      }
    };
  }

  /**
   * Creates a string-backed enum/select property.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @param values selectable values
   * @return selection property descriptor
   */
  public static PrefabProperty<String> selection(
      String key, String displayName, String defaultValue, List<String> values) {
    return selection(key, displayName, defaultValue, values, PrefabPropertyType.ENUM);
  }

  /**
   * Creates a property choosing any decoration. The value is the {@link Deco} name, the editor
   * shows the decorations as images.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default decoration
   * @return decoration property descriptor
   */
  public static PrefabProperty<String> decoration(
      String key, String displayName, Deco defaultValue) {
    return decoration(key, displayName, defaultValue, List.of(Deco.values()));
  }

  /**
   * Creates a property choosing one of some decorations. The value is the {@link Deco} name, the
   * editor shows the decorations as images.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default decoration
   * @param choices selectable decorations, in editor order
   * @return decoration property descriptor
   */
  public static PrefabProperty<String> decoration(
      String key, String displayName, Deco defaultValue, List<Deco> choices) {
    return selection(
        key,
        displayName,
        defaultValue.name(),
        choices.stream().map(Deco::name).toList(),
        PrefabPropertyType.DECO);
  }

  /**
   * Creates a property choosing one of some decorations, or none. The value is the {@link Deco}
   * name or {@link #NO_DECORATION}, which is the default.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param choices selectable decorations, in editor order
   * @return decoration property descriptor
   */
  public static PrefabProperty<String> optionalDecoration(
      String key, String displayName, List<Deco> choices) {
    List<String> values = new ArrayList<>();
    values.add(NO_DECORATION);
    for (Deco deco : choices) values.add(deco.name());
    return selection(key, displayName, NO_DECORATION, values, PrefabPropertyType.DECO);
  }

  private static PrefabProperty<String> selection(
      String key,
      String displayName,
      String defaultValue,
      List<String> values,
      PrefabPropertyType type) {
    List<String> allowedValues = List.copyOf(values);
    if (allowedValues.isEmpty() || !allowedValues.contains(defaultValue)) {
      throw new IllegalArgumentException("selection values must contain the default");
    }
    return new PrefabProperty<>(key, displayName, type, defaultValue) {
      @Override
      public String decode(JsonNode node) {
        if (!node.isTextual()) throw invalid(key, "must be a string");
        return validate(node.asText());
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, String value) {
        return mapper.getNodeFactory().textNode(validate(value));
      }

      @Override
      public List<String> choices() {
        return allowedValues;
      }

      private String validate(String value) {
        if (!allowedValues.contains(value)) {
          throw invalid(key, "must be one of " + allowedValues);
        }
        return value;
      }
    };
  }

  /**
   * Creates a string-backed select property whose choices are computed when the editor asks for
   * them, e.g. from a registry that is filled at runtime.
   *
   * <p>Any non-blank value is accepted, since a value that is not offered yet may become available
   * later. Prefabs have to handle unknown values when they spawn.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default value
   * @param values supplies the currently selectable values
   * @return selection property descriptor
   */
  public static PrefabProperty<String> openSelection(
      String key, String displayName, String defaultValue, Supplier<List<String>> values) {
    return openSelection(key, displayName, PrefabPropertyType.ENUM, defaultValue, values);
  }

  /**
   * Creates a property naming a sound by its name, the file name below {@code sounds/} without
   * extension. Like an {@link #openSelection}, it accepts sounds that are not offered.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default sound name
   * @param values supplies the currently selectable values, e.g. the sound names
   * @return sound property descriptor
   */
  public static PrefabProperty<String> sound(
      String key, String displayName, String defaultValue, Supplier<List<String>> values) {
    return openSelection(key, displayName, PrefabPropertyType.SOUND, defaultValue, values);
  }

  private static PrefabProperty<String> openSelection(
      String key,
      String displayName,
      PrefabPropertyType type,
      String defaultValue,
      Supplier<List<String>> values) {
    Objects.requireNonNull(values, "values");
    return new PrefabProperty<>(key, displayName, type, defaultValue) {
      @Override
      public String decode(JsonNode node) {
        if (!node.isTextual() || node.asText().isBlank()) {
          throw invalid(key, "must be a non-empty string");
        }
        return node.asText();
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, String value) {
        if (value == null || value.isBlank()) throw invalid(key, "must be a non-empty string");
        return mapper.getNodeFactory().textNode(value);
      }

      @Override
      public List<String> choices() {
        return values.get();
      }
    };
  }

  /**
   * Creates a finite world-point property.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default point
   * @return point property descriptor
   */
  public static PrefabProperty<Point> point(String key, String displayName, Point defaultValue) {
    return point(key, displayName, defaultValue, ZERO_POINT);
  }

  /**
   * Creates a finite world-point property with an editor feedback offset.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default point
   * @param editorFeedbackOffset visual offset for editor feedback markers
   * @return point property descriptor
   */
  public static PrefabProperty<Point> point(
      String key, String displayName, Point defaultValue, Point editorFeedbackOffset) {
    Objects.requireNonNull(editorFeedbackOffset, "editorFeedbackOffset");
    if (!Float.isFinite(editorFeedbackOffset.x()) || !Float.isFinite(editorFeedbackOffset.y())) {
      throw new IllegalArgumentException("editor feedback offset must be finite");
    }
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.POINT, defaultValue) {
      @Override
      public Point editorFeedbackOffset() {
        return editorFeedbackOffset;
      }

      @Override
      public Point decode(JsonNode node) {
        if (!node.isObject()
            || node.size() != 2
            || !node.has("x")
            || !node.has("y")
            || !node.get("x").isNumber()
            || !node.get("y").isNumber()) {
          throw invalid(key, "must be an object containing numeric x and y properties");
        }
        return validate(new Point(node.get("x").floatValue(), node.get("y").floatValue()));
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Point value) {
        Point point = validate(value);
        ObjectNode node = mapper.createObjectNode();
        node.put("x", point.x());
        node.put("y", point.y());
        return node;
      }

      private Point validate(Point point) {
        if (!Float.isFinite(point.x()) || !Float.isFinite(point.y())) {
          throw invalid(key, "must contain finite coordinates");
        }
        return point;
      }
    };
  }

  /**
   * Creates a finite, normalized world-region property.
   *
   * <p>The serialized form is an object with {@code bottomLeft} and {@code topRight} point objects,
   * each containing numeric {@code x} and {@code y} coordinates. Reversed corners are normalized;
   * zero-area regions are valid.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default region
   * @return region property descriptor
   */
  public static PrefabProperty<Region> region(String key, String displayName, Region defaultValue) {
    Objects.requireNonNull(defaultValue, "defaultValue");
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.REGION, defaultValue) {
      @Override
      public Region decode(JsonNode node) {
        if (node == null
            || !node.isObject()
            || node.size() != 2
            || !node.has("bottomLeft")
            || !node.has("topRight")) {
          throw invalid(key, "must contain bottomLeft and topRight point objects");
        }
        return validate(
            new Region(
                decodePoint(node.get("bottomLeft"), key), decodePoint(node.get("topRight"), key)));
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Region value) {
        Region region = validate(value);
        ObjectNode node = mapper.createObjectNode();
        node.set("bottomLeft", encodePoint(mapper, region.bottomLeft()));
        node.set("topRight", encodePoint(mapper, region.topRight()));
        return node;
      }

      private Region validate(Region value) {
        if (value == null) throw invalid(key, "must not be null");
        try {
          return new Region(value.bottomLeft(), value.topRight());
        } catch (IllegalArgumentException exception) {
          throw invalid(key, "must contain finite coordinates");
        }
      }
    };
  }

  /**
   * Creates a finite vector property.
   *
   * <p>The serialized form is an object containing numeric {@code x} and {@code y} components.
   * Unlike a point, a vector is not a world position and is not translated with a level.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default vector
   * @return vector property descriptor
   */
  public static PrefabProperty<Vector2> vector2(
      String key, String displayName, Vector2 defaultValue) {
    Vector2 validatedDefault = validateVector(key, defaultValue);
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.VECTOR2, validatedDefault) {
      @Override
      public Vector2 decode(JsonNode node) {
        Point point = decodePoint(node, key);
        return validateVector(key, Vector2.of(point.x(), point.y()));
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Vector2 value) {
        return encodeVector(mapper, validateVector(key, value));
      }
    };
  }

  /**
   * Creates a color property encoded as eight hexadecimal RGBA digits.
   *
   * <p>Input accepts exactly eight hexadecimal digits, optionally prefixed with {@code #}, in
   * either case. Output is always eight uppercase digits without a prefix. Typed colors must have
   * finite red, green, blue, and alpha channels in the inclusive range from zero to one.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param defaultValue default color
   * @return color property descriptor
   */
  public static PrefabProperty<Color> color(String key, String displayName, Color defaultValue) {
    Color validatedDefault = new Color(validateColor(key, defaultValue));
    return new PrefabProperty<>(key, displayName, PrefabPropertyType.COLOR, validatedDefault) {
      @Override
      public Color decode(JsonNode node) {
        if (node == null || !node.isTextual()) {
          throw invalid(key, "must be an eight-digit RGBA hexadecimal string");
        }
        String encoded = node.asText();
        if (encoded.startsWith("#")) encoded = encoded.substring(1);
        if (encoded.length() != 8 || !isAsciiHex(encoded)) {
          throw invalid(key, "must be an eight-digit RGBA hexadecimal string");
        }
        int red = Integer.parseInt(encoded.substring(0, 2), 16);
        int green = Integer.parseInt(encoded.substring(2, 4), 16);
        int blue = Integer.parseInt(encoded.substring(4, 6), 16);
        int alpha = Integer.parseInt(encoded.substring(6, 8), 16);
        return new Color(red / 255f, green / 255f, blue / 255f, alpha / 255f);
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, Color value) {
        Color color = validateColor(key, value);
        return mapper
            .getNodeFactory()
            .textNode(
                String.format(
                    Locale.ROOT,
                    "%02X%02X%02X%02X",
                    Math.round(color.r * 255f),
                    Math.round(color.g * 255f),
                    Math.round(color.b * 255f),
                    Math.round(color.a * 255f)));
      }
    };
  }

  /**
   * Creates a shader selection property with per-shader parameters.
   *
   * <p>The serialized form is an object containing the selected shader ID under {@code shader} and
   * the shader's own parameter values under {@code parameters}. Which parameters exist depends on
   * the selected shader, see {@link PrefabShaders}. Omitted parameters use their defaults.
   *
   * @param key serialized key
   * @param displayName editor label
   * @param allowedShaders shader classes selectable through this property; the first is the
   *     default. Every class must be registered in {@link PrefabShaders}.
   * @return shader parameters property descriptor
   */
  @SafeVarargs
  public static PrefabProperty<ShaderParameters> shaderParameters(
      String key, String displayName, Class<? extends AbstractShader>... allowedShaders) {
    if (allowedShaders.length == 0) {
      throw new IllegalArgumentException("at least one shader must be allowed");
    }
    List<PrefabShader<?>> shaders =
        Arrays.stream(allowedShaders).<PrefabShader<?>>map(PrefabShaders::require).toList();
    if (shaders.stream().distinct().count() != shaders.size()) {
      throw new IllegalArgumentException("allowed shaders must not contain duplicates");
    }
    return new PrefabProperty<>(
        key, displayName, PrefabPropertyType.SHADER_PARAMETERS, shaders.getFirst().defaults()) {
      @Override
      public ShaderParameters decode(JsonNode node) {
        if (node == null
            || !node.isObject()
            || !node.has("shader")
            || !node.get("shader").isTextual()) {
          throw invalid(key, "must be an object containing a shader ID");
        }
        for (Map.Entry<String, JsonNode> property : node.properties()) {
          if (!property.getKey().equals("shader") && !property.getKey().equals("parameters")) {
            throw invalid(key, "contains unknown property '" + property.getKey() + "'");
          }
        }
        PrefabShader<?> shader = validate(PrefabShaders.find(node.get("shader").asText()));
        JsonNode parametersNode = node.get("parameters");
        Map<String, JsonNode> parameters = new LinkedHashMap<>();
        if (parametersNode != null) {
          if (!parametersNode.isObject()) throw invalid(key, "parameters must be an object");
          parametersNode
              .properties()
              .forEach(entry -> parameters.put(entry.getKey(), entry.getValue()));
        }
        try {
          return new ShaderParameters(shader, parameters);
        } catch (IllegalArgumentException exception) {
          throw invalid(key, "has invalid shader parameters: " + exception.getMessage());
        }
      }

      @Override
      public JsonNode encode(ObjectMapper mapper, ShaderParameters value) {
        if (value == null) throw invalid(key, "must not be null");
        validate(Optional.of(value.shader()));
        ObjectNode node = mapper.createObjectNode();
        node.put("shader", value.shader().id());
        ObjectNode parameters = mapper.createObjectNode();
        value.values().forEach(parameters::set);
        node.set("parameters", parameters);
        return node;
      }

      @Override
      public List<PrefabShader<?>> shaderChoices() {
        return shaders;
      }

      private PrefabShader<?> validate(Optional<PrefabShader<?>> shader) {
        if (shader.isEmpty() || !shaders.contains(shader.get())) {
          throw invalid(
              key, "must select one of " + shaders.stream().map(PrefabShader::id).toList());
        }
        return shader.get();
      }
    };
  }

  /**
   * Selectable values for enum properties.
   *
   * @return empty for non-enum properties
   */
  public List<String> choices() {
    return List.of();
  }

  /**
   * Selectable shaders for shader parameter properties.
   *
   * @return empty for non-shader properties
   */
  public List<PrefabShader<?>> shaderChoices() {
    return List.of();
  }

  /**
   * Optional numeric lower bound for generated editor controls.
   *
   * @return lower bound, if this is a bounded numeric property
   */
  public Optional<Number> minimum() {
    return Optional.empty();
  }

  /**
   * Optional numeric upper bound for generated editor controls.
   *
   * @return upper bound, if this is a bounded numeric property
   */
  public Optional<Number> maximum() {
    return Optional.empty();
  }

  /**
   * Optional step size for generated numeric slider controls.
   *
   * @return slider step, if this is a slider property
   */
  public Optional<Number> step() {
    return Optional.empty();
  }

  private static String requireText(String value, String field) {
    Objects.requireNonNull(value, field);
    if (value.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
    return value;
  }

  private static IllegalArgumentException invalid(String key, String message) {
    return new IllegalArgumentException("Prefab property '" + key + "' " + message);
  }

  private static Point decodePoint(JsonNode node, String key) {
    if (node == null
        || !node.isObject()
        || node.size() != 2
        || !node.has("x")
        || !node.has("y")
        || !node.get("x").isNumber()
        || !node.get("y").isNumber()) {
      throw invalid(key, "must be an object containing numeric x and y properties");
    }
    Point point = new Point(node.get("x").floatValue(), node.get("y").floatValue());
    if (!Float.isFinite(point.x()) || !Float.isFinite(point.y())) {
      throw invalid(key, "must contain finite coordinates");
    }
    return point;
  }

  private static ObjectNode encodePoint(ObjectMapper mapper, Point point) {
    ObjectNode node = mapper.createObjectNode();
    node.put("x", point.x());
    node.put("y", point.y());
    return node;
  }

  private static ObjectNode encodeVector(ObjectMapper mapper, Vector2 vector) {
    ObjectNode node = mapper.createObjectNode();
    node.put("x", vector.x());
    node.put("y", vector.y());
    return node;
  }

  private static Vector2 validateVector(String key, Vector2 vector) {
    if (vector == null || !Float.isFinite(vector.x()) || !Float.isFinite(vector.y())) {
      throw invalid(key, "must contain finite x and y components");
    }
    return Vector2.of(vector.x(), vector.y());
  }

  private static Color validateColor(String key, Color color) {
    if (color == null
        || !validColorChannel(color.r)
        || !validColorChannel(color.g)
        || !validColorChannel(color.b)
        || !validColorChannel(color.a)) {
      throw invalid(key, "must contain finite RGBA channels between zero and one");
    }
    return color;
  }

  private static boolean validColorChannel(float value) {
    return Float.isFinite(value) && value >= 0 && value <= 1;
  }

  private static boolean isAsciiHex(String value) {
    for (int i = 0; i < value.length(); i++) {
      char digit = value.charAt(i);
      if (!((digit >= '0' && digit <= '9')
          || (digit >= 'a' && digit <= 'f')
          || (digit >= 'A' && digit <= 'F'))) {
        return false;
      }
    }
    return true;
  }
}
