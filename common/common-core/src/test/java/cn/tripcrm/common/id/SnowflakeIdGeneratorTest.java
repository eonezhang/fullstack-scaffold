package cn.tripcrm.common.id;

import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SnowflakeIdGeneratorTest {
  private static final int IDS_PER_TASK = 250;
  private static final int TASK_COUNT = 4;

  @Test
  void generatesIncreasingValuesInSingleThread() {
    SnowflakeIdGenerator generator = SnowflakeIdGenerator.create(1L, 1L);

    long first = generator.nextId();
    long second = generator.nextId();

    assertThat(second).isGreaterThan(first);
  }

  @Test
  void generatesUniqueValuesAcrossConcurrentCallers() throws Exception {
    SnowflakeIdGenerator generator = SnowflakeIdGenerator.create(2L, 3L);
    Set<Long> ids = ConcurrentHashMap.newKeySet();
    ExecutorService executorService = Executors.newFixedThreadPool(TASK_COUNT);

    try {
      Set<Callable<Void>> tasks = ConcurrentHashMap.newKeySet();
      for (int taskIndex = 0; taskIndex < TASK_COUNT; taskIndex++) {
        tasks.add(
            () -> {
              for (int idIndex = 0; idIndex < IDS_PER_TASK; idIndex++) {
                ids.add(generator.nextId());
              }
              return null;
            });
      }

      for (Future<Void> future : executorService.invokeAll(tasks)) {
        future.get();
      }
    } finally {
      executorService.shutdownNow();
    }

    assertThat(ids).hasSize(IDS_PER_TASK * TASK_COUNT);
  }
}
