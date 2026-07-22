package cn.tripcrm.authserver.infrastructure.messaging;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import cn.tripcrm.domain.event.OrgnizationApprovedEvent;

@Component
public class OrganizationApproveEventStreamConsumer
    implements StreamListener<String, MapRecord<String, String, String>> {
  private static final Logger LOGGER =
      LoggerFactory.getLogger(OrganizationApproveEventStreamConsumer.class);
  private final StringRedisTemplate redisTemplate;

  public OrganizationApproveEventStreamConsumer(
      @Qualifier("streamStringRedisTemplate") StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  @Override
  public void onMessage(MapRecord<String, String, String> message) {
    String messageId = message.getId().getValue();
    Map<String, String> body = message.getValue();
    OrgnizationApprovedEvent event = OrgnizationApprovedEvent.fromMap(body);

    try {
      // 核心业务处理
      processBusinessLogic(event);

      // 业务处理完全成功后，才执行 XACK
      redisTemplate
          .opsForStream()
          .acknowledge(
              OrgnizationApprovedEvent.STREAM_KEY,
              OrgnizationApprovedEvent.GROUP_NAME,
              message.getId());
      if (LOGGER.isInfoEnabled()) {
        LOGGER.info("消息处理成功并 ACK, ID: {}", messageId);
      }

    } catch (Exception e) {
      // Java 25 模式匹配异常分类处理
      switch (e) {
        case IllegalArgumentException ex -> {
          if (LOGGER.isErrorEnabled()) {
            LOGGER.error("致命参数错误 [ID: {}], 不处理直接抛出交给死信逻辑: {}", messageId, ex.getMessage());
          }
        }
        case RuntimeException ex -> {
          if (LOGGER.isWarnEnabled()) {
            LOGGER.warn("业务暂态异常 [ID: {}], 留存 PEL 等待恢复 Job 重试: {}", messageId, ex.getMessage());
          }
        }
        default -> {
          if (LOGGER.isErrorEnabled()) {
            LOGGER.error("未知系统异常 [ID: {}]: {}", messageId, e.getMessage(), e);
          }
        }
      }
      // 决不执行 XACK！
    }
  }

  private void processBusinessLogic(OrgnizationApprovedEvent event) {
    if (LOGGER.isInfoEnabled()) {
      LOGGER.info(
          "成功处理Organization Approved逻辑, orgId: {}, userId: {}, role: {}",
          event.orgId(),
          event.userId(),
          event.role());
    }
  }
}
