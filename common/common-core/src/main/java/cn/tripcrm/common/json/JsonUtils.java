package cn.tripcrm.common.json;

import java.util.List;
import java.util.Objects;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public final class JsonUtils {
  private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

  private JsonUtils() {
    throw new UnsupportedOperationException("Utility class must not be instantiated.");
  }

  /**
   * Serializes a value to its JSON representation.
   *
   * @param value value to serialize
   * @return serialized JSON payload
   */
  public static String toJson(Object value) {
    try {
      return JSON_MAPPER.writeValueAsString(value);
    } catch (JacksonException exception) {
      throw new JsonProcessingRuntimeException("Failed to serialize object to JSON.", exception);
    }
  }

  /**
   * Deserializes a JSON payload into the requested type.
   *
   * @param json JSON payload to deserialize
   * @param targetType target Java type
   * @param <T> target type parameter
   * @return deserialized value
   */
  public static <T> T fromJson(String json, Class<T> targetType) {
    try {
      return JSON_MAPPER.readValue(
          json, Objects.requireNonNull(targetType, "targetType must not be null"));
    } catch (JacksonException exception) {
      throw new JsonProcessingRuntimeException("Failed to deserialize JSON.", exception);
    }
  }

  /**
   * Deserializes a JSON array payload into a typed list.
   *
   * @param json JSON array payload to deserialize
   * @param elementType element Java type
   * @param <T> list element type parameter
   * @return deserialized list
   */
  public static <T> List<T> fromJsonList(String json, Class<T> elementType) {
    try {
      return JSON_MAPPER
          .readerForListOf(Objects.requireNonNull(elementType, "elementType must not be null"))
          .readValue(json);
    } catch (JacksonException exception) {
      throw new JsonProcessingRuntimeException("Failed to deserialize JSON list.", exception);
    }
  }

  /**
   * Parses a JSON payload into a tree model.
   *
   * @param json JSON payload to parse
   * @return parsed JSON tree
   */
  public static JsonNode readTree(String json) {
    try {
      return JSON_MAPPER.readTree(json);
    } catch (JacksonException exception) {
      throw new JsonProcessingRuntimeException("Failed to parse JSON tree.", exception);
    }
  }
}
