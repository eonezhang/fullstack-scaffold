package cn.tripcrm.authserver.infrastructure.messaging;

import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.PendingMessage;
import org.springframework.data.redis.connection.stream.PendingMessages;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import cn.tripcrm.domain.event.OrgnizationApprovedEvent;

@Component
// @EnableScheduling
public class PendingMessageRecoveryJob {
  private static final String STREAM_KEY = OrgnizationApprovedEvent.STREAM_KEY;
  private static final String GROUP_NAME = OrgnizationApprovedEvent.GROUP_NAME;
  private static final String DLQ_STREAM_KEY = STREAM_KEY + ":dlq";
  private static final String RECOVERY_CONSUMER = "recovery-worker";
  private static final int MAX_RETRIES = 3;
  private static final long MIN_PENDING_AGE_MILLIS = 30_000L;
  private static final Logger LOGGER = LoggerFactory.getLogger(PendingMessageRecoveryJob.class);

  private final StringRedisTemplate redisTemplate;
  private final DefaultRedisScript<Long> moveToDlqScript;
  private final ObjectMapper objectMapper;

  public PendingMessageRecoveryJob(
      StringRedisTemplate redisTemplate,
      DefaultRedisScript<Long> moveToDlqScript,
      ObjectMapper objectMapper) {
    this.redisTemplate = redisTemplate;
    this.moveToDlqScript = moveToDlqScript;
    this.objectMapper = objectMapper;
  }

  @Scheduled(fixedDelay = 60000) // 每分钟巡检一次 PEL
  public void recoverPendingMessages() {
    try {
      PendingMessages pendingMessages =
          redisTemplate.opsForStream().pending(STREAM_KEY, GROUP_NAME, Range.unbounded(), 100L);

      if (pendingMessages.isEmpty()) {
        return;
      }

      for (PendingMessage pending : pendingMessages) {
        processPendingMessage(pending);
      }
    } catch (Exception e) {
      if (LOGGER.isErrorEnabled()) {
        LOGGER.error("PEL 巡检异常", e);
      }
    }
  }

  private void processPendingMessage(PendingMessage pending) {
    if (pending.getElapsedTimeSinceLastDelivery().toMillis() < MIN_PENDING_AGE_MILLIS) {
      return;
    }

    RecordId messageId = pending.getId();
    long totalDeliveryCount = pending.getTotalDeliveryCount();
    if (totalDeliveryCount > MAX_RETRIES) {
      atomicMoveToDeadLetterQueue(messageId);
      return;
    }

    var claimedRecords =
        redisTemplate
            .opsForStream()
            .claim(STREAM_KEY, GROUP_NAME, RECOVERY_CONSUMER, Duration.ofSeconds(30), messageId);
    for (var record : claimedRecords) {
      handleClaimedRecord(messageId, totalDeliveryCount, record);
    }
  }

  private void handleClaimedRecord(RecordId messageId, long totalDeliveryCount, Object record) {
    if (LOGGER.isInfoEnabled()) {
      LOGGER.info("成功 Claim 挂起消息 [ID: {}], 重试次数: {}", messageId, totalDeliveryCount);
    }
    try {
      // 业务逻辑处理，尝试重新处理...
      if (LOGGER.isInfoEnabled()) {
        LOGGER.info("organization approved event: {}", record);
      }
      redisTemplate.opsForStream().acknowledge(STREAM_KEY, GROUP_NAME, messageId);
    } catch (Exception e) {
      if (LOGGER.isWarnEnabled()) {
        LOGGER.warn("重试处理再次失败, 等待下一次周期巡检");
      }
    }
  }

  /** 利用 Lua 脚本实现原子转移死信队列 */
  private void atomicMoveToDeadLetterQueue(RecordId messageId) {
    try {
      var records =
          redisTemplate
              .opsForStream()
              .range(
                  STREAM_KEY,
                  Range.of(
                      Range.Bound.inclusive(messageId.getValue()),
                      Range.Bound.inclusive(messageId.getValue())));

      if (records != null && !records.isEmpty()) {
        var rawRecord = records.getFirst(); // Java 21+ Sequenced Collections API
        String payloadJson = objectMapper.writeValueAsString(rawRecord.getValue());

        // 执行 Lua 脚本：原子进行 XADD 和 XACK
        Long result =
            redisTemplate.execute(
                moveToDlqScript,
                List.of(STREAM_KEY, DLQ_STREAM_KEY),
                GROUP_NAME,
                messageId.getValue(),
                payloadJson);

        if (Long.valueOf(1).equals(result)) {
          if (LOGGER.isWarnEnabled()) {
            LOGGER.warn(
                "消息 [ID: {}] 超过最大重试次数 ({}), 已原子转移至死信队列: {}",
                messageId,
                MAX_RETRIES,
                DLQ_STREAM_KEY);
          }
        }
      }
    } catch (Exception e) {
      if (LOGGER.isErrorEnabled()) {
        LOGGER.error("原子转移死信队列失败 [ID: {}]", messageId, e);
      }
    }
  }
}
