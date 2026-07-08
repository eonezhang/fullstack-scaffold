package cn.tripcrm.common.events;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Events {
  // 这里可以根据需要添加参数，例如是否在方法执行前强行清理旧事件上下文（防污染）
  boolean clearContextBefore() default false;
}
