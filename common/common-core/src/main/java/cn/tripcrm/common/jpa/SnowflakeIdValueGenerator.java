package cn.tripcrm.common.jpa;

import java.lang.reflect.Member;
import java.util.EnumSet;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;
import org.hibernate.generator.GeneratorCreationContext;

import cn.tripcrm.common.id.SnowflakeIdGenerator;

public class SnowflakeIdValueGenerator implements BeforeExecutionGenerator {
  private static final long serialVersionUID = 1L;
  private static final SnowflakeIdGenerator ID_GENERATOR = SnowflakeIdGenerator.systemDefault();

  public SnowflakeIdValueGenerator() {}

  public SnowflakeIdValueGenerator(
      SnowflakeId annotation, Member member, GeneratorCreationContext context) {
    // Snowflake ID generation is marker-based and needs no per-member configuration.
  }

  @Override
  public Object generate(
      SharedSessionContractImplementor session,
      Object owner,
      Object currentValue,
      EventType eventType) {
    return currentValue != null ? currentValue : ID_GENERATOR.nextId();
  }

  @Override
  public EnumSet<EventType> getEventTypes() {
    return EventTypeSets.INSERT_ONLY;
  }

  @Override
  public boolean allowAssignedIdentifiers() {
    return true;
  }
}
