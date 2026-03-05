package com.example.adfrunner.util;

import java.time.Duration;
import java.time.Instant;

/** Simple elapsed timer helper. */
public final class TimerUtil {
  private final Instant start = Instant.now();

  public long elapsedMs() {
    return Duration.between(start, Instant.now()).toMillis();
  }
}
