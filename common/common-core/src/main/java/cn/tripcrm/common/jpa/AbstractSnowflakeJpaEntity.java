package cn.tripcrm.common.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Base JPA entity with an automatically generated Snowflake ID. Inherits createdAt and updatedAt
 * tracking from {@link AbstractJpaEntity}.
 */
@MappedSuperclass
public abstract class AbstractSnowflakeJpaEntity extends AbstractJpaEntity {

  @Id
  @SnowflakeId
  @Column(nullable = false, updatable = false)
  private Long id;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }
}
