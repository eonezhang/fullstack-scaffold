package cn.tripcrm.common.jpa;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.hibernate.annotations.IdGeneratorType;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@IdGeneratorType(SnowflakeIdValueGenerator.class)
public @interface SnowflakeId {
  // Marker annotation for Hibernate-backed Snowflake ID generation.
}
