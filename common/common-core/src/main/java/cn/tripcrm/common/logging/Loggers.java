package cn.tripcrm.common.logging;

import java.util.StringJoiner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Loggers {
  private Loggers() {
    throw new UnsupportedOperationException("Utility class must not be instantiated.");
  }

  public static Logger getLogger(Class<?> type) {
    return LoggerFactory.getLogger(type);
  }

  public static String message(String action, Object... keyValues) {
    if (keyValues.length % 2 != 0) {
      throw new IllegalArgumentException("keyValues must contain an even number of items.");
    }

    StringJoiner joiner = new StringJoiner(", ", action + " [", "]");
    for (int index = 0; index < keyValues.length; index += 2) {
      joiner.add(keyValues[index] + "=" + keyValues[index + 1]);
    }
    return joiner.toString();
  }
}
