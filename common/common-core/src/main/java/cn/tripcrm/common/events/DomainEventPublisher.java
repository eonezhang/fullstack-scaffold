package cn.tripcrm.common.events;

import java.util.ArrayList;
import java.util.List;

public final class DomainEventPublisher {
  // 线程绑定的事件暂存器
  private static final ThreadLocal<List<Object>> EVENT_BUFFER =
      ThreadLocal.withInitial(ArrayList::new);

  // 供给 Domain 层（聚合根、领域服务、Helpers）随时随地免导包调用
  public static void publish(Object event) {
    if (event != null) {
      EVENT_BUFFER.get().add(event);
    }
  }

  // 仅供基础设施层/切面层调用的内部管理方法
  public static List<Object> getAndClear() {
    List<Object> events = new ArrayList<>(EVENT_BUFFER.get());
    EVENT_BUFFER.get().clear();
    return events;
  }

  public static void clear() {
    EVENT_BUFFER.remove();
  }
}
