package cn.tripcrm.cmsserver.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/** Configures asynchronous executors for CMS background work. */
@Configuration
public class CmsAsyncConfiguration {

  /**
   * Creates the shared executor used for invitation post-commit background work.
   *
   * @return configured background task executor
   */
  @Bean("backgroundTaskExecutor")
  public Executor backgroundTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setThreadNamePrefix("cms-invitation-background-");
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(4);
    executor.setQueueCapacity(200);
    executor.setWaitForTasksToCompleteOnShutdown(true);
    executor.setAwaitTerminationSeconds(30);
    executor.initialize();
    return executor;
  }
}
