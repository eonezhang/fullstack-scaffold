package cn.tripcrm.common.json;

import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public final class JsonUtils {
  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder()
          .addModule(new JavaTimeModule())
          .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
          .build();

  private JsonUtils() {
    throw new UnsupportedOperationException("Utility class must not be instantiated.");
  }

  public static String toJson(Object value) {
    try {
      return OBJECT_MAPPER.writeValueAsString(value);
    } catch (JsonProcessingException exception) {
      throw new JsonProcessingRuntimeException("Failed to serialize object to JSON.", exception);
    }
  }

  public static <T> T fromJson(String json, Class<T> targetType) {
    try {
      return OBJECT_MAPPER.readValue(json, targetType);
    } catch (JsonProcessingException exception) {
      throw new JsonProcessingRuntimeException("Failed to deserialize JSON.", exception);
    }
  }

  public static <T> List<T> fromJsonList(String json, Class<T> elementType) {
    try {
      CollectionType listType =
          OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, elementType);
      return OBJECT_MAPPER.readValue(json, listType);
    } catch (JsonProcessingException exception) {
      throw new JsonProcessingRuntimeException("Failed to deserialize JSON list.", exception);
    }
  }

  public static JsonNode readTree(String json) {
    try {
      return OBJECT_MAPPER.readTree(json);
    } catch (JsonProcessingException exception) {
      throw new JsonProcessingRuntimeException("Failed to parse JSON tree.", exception);
    }
  }
}
