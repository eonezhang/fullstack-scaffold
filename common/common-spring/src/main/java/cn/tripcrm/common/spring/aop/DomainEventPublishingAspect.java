package cn.tripcrm.common.spring.aop;

import java.util.List;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import cn.tripcrm.common.events.DomainEventPublisher;
import cn.tripcrm.common.events.Events;

@Aspect
@Component
public class DomainEventPublishingAspect {

  private final ApplicationEventPublisher springEventPublisher;

  public DomainEventPublishingAspect(ApplicationEventPublisher springEventPublisher) {
    this.springEventPublisher = springEventPublisher;
  }

  // 1. 精确拦截：所有标记了 @Events 注解的方法
  @Pointcut("@annotation(eventsAnnotation)")
  public void methodsWithEvents(Events eventsAnnotation) {
    // Pointcut signature method.
  }

  // 可选：如果配置了 clearContextBefore = true，则在执行前清理当前虚拟线程数据
  @Before("methodsWithEvents(eventsAnnotation)")
  public void beforeMethod(Events eventsAnnotation) {
    if (eventsAnnotation.clearContextBefore()) {
      DomainEventPublisher.clear();
    }
  }

  // 2. 成功返回后：提取并统一广播事件
  @AfterReturning("methodsWithEvents(eventsAnnotation)")
  public void publishEventsOnSuccess(Events eventsAnnotation) {
    List<Object> events = DomainEventPublisher.getAndClear();
    if (!events.isEmpty()) {
      events.forEach(springEventPublisher::publishEvent);
    }
  }

  // 3. 最终拦截：无论成功还是抛异常，在 finally 块中必须清除 ThreadLocal 上下文
  @After("methodsWithEvents(eventsAnnotation)")
  public void clearThreadLocalContext(Events eventsAnnotation) {
    DomainEventPublisher.clear();
  }
}
