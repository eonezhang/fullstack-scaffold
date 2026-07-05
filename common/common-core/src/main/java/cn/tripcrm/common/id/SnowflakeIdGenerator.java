package cn.tripcrm.common.id;

import java.time.Instant;

public final class SnowflakeIdGenerator {
  private static final long INITIAL_SEQUENCE = 0L;
  private static final long CUSTOM_EPOCH = Instant.parse("2024-01-01T00:00:00Z").toEpochMilli();
  private static final long WORKER_ID_BITS = 5L;
  private static final long DATACENTER_ID_BITS = 5L;
  private static final long SEQUENCE_BITS = 12L;
  private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
  private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);
  private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);
  private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
  private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
  private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;
  private static final SnowflakeIdGenerator SYSTEM_DEFAULT =
      new SnowflakeIdGenerator(readConfiguredId("worker-id"), readConfiguredId("datacenter-id"));

  private final long workerId;
  private final long datacenterId;
  private final Object lock = new Object();
  private long lastTimestamp = -1L;
  private long sequence;

  private SnowflakeIdGenerator(long workerId, long datacenterId) {
    validateRange("workerId", workerId, MAX_WORKER_ID);
    validateRange("datacenterId", datacenterId, MAX_DATACENTER_ID);
    this.workerId = workerId;
    this.datacenterId = datacenterId;
  }

  public static SnowflakeIdGenerator create(long workerId, long datacenterId) {
    return new SnowflakeIdGenerator(workerId, datacenterId);
  }

  public static SnowflakeIdGenerator systemDefault() {
    return SYSTEM_DEFAULT;
  }

  public long nextId() {
    synchronized (lock) {
      long timestamp = currentTime();
      if (timestamp < lastTimestamp) {
        throw new IllegalStateException("Snowflake clock moved backwards.");
      }

      if (timestamp == lastTimestamp) {
        sequence = (sequence + 1L) & SEQUENCE_MASK;
        if (sequence == INITIAL_SEQUENCE) {
          timestamp = waitForNextMillis(timestamp);
        }
      } else {
        sequence = INITIAL_SEQUENCE;
      }

      lastTimestamp = timestamp;
      return ((timestamp - CUSTOM_EPOCH) << TIMESTAMP_SHIFT)
          | (datacenterId << DATACENTER_ID_SHIFT)
          | (workerId << WORKER_ID_SHIFT)
          | sequence;
    }
  }

  private static long readConfiguredId(String suffix) {
    String propertyName = "tripcrm.snowflake." + suffix;
    String envName = "TRIPCRM_SNOWFLAKE_" + suffix.replace('-', '_').toUpperCase();
    String rawValue = System.getProperty(propertyName, System.getenv(envName));
    if (rawValue == null || rawValue.isBlank()) {
      return 0L;
    }
    return Long.parseLong(rawValue);
  }

  private static void validateRange(String name, long value, long max) {
    if (value < 0L || value > max) {
      throw new IllegalArgumentException(name + " must be between 0 and " + max + ".");
    }
  }

  private static long currentTime() {
    return System.currentTimeMillis();
  }

  private long waitForNextMillis(long timestamp) {
    long nextTimestamp = currentTime();
    while (nextTimestamp <= timestamp) {
      nextTimestamp = currentTime();
    }
    return nextTimestamp;
  }
}
