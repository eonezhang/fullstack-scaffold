package cn.tripcrm.common.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import org.hibernate.generator.EventType;
import org.junit.jupiter.api.Test;

class SnowflakeIdValueGeneratorTest {
  private final SnowflakeIdValueGenerator generator = new SnowflakeIdValueGenerator();

  @Test
  void generatesValueWhenCurrentValueIsNull() {
    Object generated = generator.generate(null, new Object(), null, EventType.INSERT);

    assertThat(generated).isInstanceOf(Long.class);
  }

  @Test
  void keepsAssignedIdentifierWhenPresent() {
    Object generated = generator.generate(null, new Object(), 42L, EventType.INSERT);

    assertThat(generated).isEqualTo(42L);
  }
}
