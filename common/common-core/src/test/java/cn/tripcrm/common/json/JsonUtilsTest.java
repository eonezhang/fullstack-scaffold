package cn.tripcrm.common.json;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class JsonUtilsTest {
  @Test
  void serializesAndDeserializesPlainObjects() {
    SamplePayload payload = new SamplePayload("alice", Instant.parse("2024-01-01T00:00:00Z"));

    String json = JsonUtils.toJson(payload);
    SamplePayload restored = JsonUtils.fromJson(json, SamplePayload.class);

    assertThat(restored.name()).isEqualTo("alice");
    assertThat(restored.createdAt()).isEqualTo(Instant.parse("2024-01-01T00:00:00Z"));
  }

  @Test
  void deserializesLists() {
    List<LabelPayload> values =
        JsonUtils.fromJsonList(
            """
            [{"label":"alpha"},{"label":"beta"}]
            """,
            LabelPayload.class);

    assertThat(values).extracting(LabelPayload::label).containsExactly("alpha", "beta");
  }

  @Test
  void wrapsJsonProcessingFailures() {
    assertThatThrownBy(() -> JsonUtils.fromJson("{", LabelPayload.class))
        .isInstanceOf(JsonProcessingRuntimeException.class)
        .hasMessage("Failed to deserialize JSON.");
  }

  private record LabelPayload(String label) { }

  private record SamplePayload(String name, Instant createdAt) { }
}
