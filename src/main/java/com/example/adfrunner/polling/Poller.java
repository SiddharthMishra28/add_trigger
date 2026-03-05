package com.example.adfrunner.polling;

import com.example.adfrunner.adf.AdfClient;
import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.exception.AdfException;
import com.example.adfrunner.exception.PipelineTimeoutException;
import com.example.adfrunner.model.PipelineRunStatus;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Polls ADF pipeline status with exponential backoff and jitter. */
public class Poller {
  private static final Logger log = LoggerFactory.getLogger(Poller.class);
  private final AdfClient adfClient;
  private final AppConfig.Polling polling;

  public Poller(AdfClient adfClient, AppConfig.Polling polling) {
    this.adfClient = adfClient;
    this.polling = polling;
  }

  public PipelineRunStatus waitForCompletion(String runId, Consumer<PipelineRunStatus> callback) {
    Instant start = Instant.now();
    long interval = polling.initialIntervalMs;
    long lastHeartbeat = 0;
    int transientFailures = 0;
    while (Duration.between(start, Instant.now()).toMillis() < polling.timeoutMs) {
      PipelineRunStatus status;
      try {
        status = adfClient.getPipelineRun(runId);
        transientFailures = 0;
      } catch (AdfException e) {
        transientFailures++;
        if (transientFailures > polling.maxAttempts) {
          throw e;
        }
        log.warn("Transient ADF polling failure attempt={} runId={} message={}", transientFailures, runId, e.getMessage());
        sleep(withJitter(interval));
        interval = Math.min(polling.maxIntervalMs, interval * 2);
        continue;
      }
      callback.accept(status);
      if (status.isTerminal()) {
        return status;
      }
      long elapsed = Duration.between(start, Instant.now()).toMillis();
      if (elapsed - lastHeartbeat >= polling.heartbeatMs) {
        log.info("adf.poll heartbeat runId={} elapsedMs={} status={}", runId, elapsed, status.status());
        lastHeartbeat = elapsed;
      }
      sleep(withJitter(interval));
      interval = Math.min(polling.maxIntervalMs, interval * 2);
    }
    throw new PipelineTimeoutException("Timed out waiting for pipeline runId=" + runId + " timeoutMs=" + polling.timeoutMs);
  }

  private long withJitter(long base) {
    double jitter = ThreadLocalRandom.current().nextDouble(0.8, 1.2);
    return (long) (base * jitter);
  }

  private void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Polling interrupted", e);
    }
  }
}
