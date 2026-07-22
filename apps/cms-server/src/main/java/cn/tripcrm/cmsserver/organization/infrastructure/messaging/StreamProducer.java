package cn.tripcrm.cmsserver.organization.infrastructure.messaging;

import java.util.Objects;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.core.StringRedisTemplate;

import cn.tripcrm.domain.event.OrgnizationApprovedEvent;

public class StreamProducer {
  public static final String STREAM_KEY = "orgs:membership:stream";
  private final StringRedisTemplate redisTemplate;

  public StreamProducer(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  public RecordId sendOrgApprovedEvent(OrgnizationApprovedEvent event) {
    Objects.requireNonNull(event, "Event must not be null");

    MapRecord<String, String, String> record =
        StreamRecords.newRecord().in(STREAM_KEY).ofMap(event.toMap());

    // 发送消息
    RecordId recordId = redisTemplate.opsForStream().add(record);

    // 内存控制：近似修剪 (MINID / MAXLEN ~ 100000)，效率极高
    redisTemplate.opsForStream().trim(STREAM_KEY, 100_000, true);

    return recordId;
  }
}
