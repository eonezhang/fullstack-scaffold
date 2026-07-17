package cn.tripcrm.common.jpa;

import java.util.EnumSet;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.AnnotationBasedGenerator;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;

import cn.tripcrm.common.id.SnowflakeIdGenerator;

public class SnowflakeIdValueGenerator
    implements BeforeExecutionGenerator, AnnotationBasedGenerator<SnowflakeId> {
  private static final long serialVersionUID = 1L;
  private static final SnowflakeIdGenerator ID_GENERATOR = SnowflakeIdGenerator.systemDefault();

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
