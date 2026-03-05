package com.example.adfrunner.polling;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.adfrunner.adf.AdfClient;
import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.model.PipelineRunStatus;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class PollerTest {
  @Test
  void stopsOnTerminalStatus() {
    AtomicInteger calls = new AtomicInteger();
    AdfClient client =
        new AdfClient() {
          @Override
          public String createPipelineRun(String pipelineName, Map<String, Object> parameters) {
            return "r1";
          }

          @Override
          public PipelineRunStatus getPipelineRun(String runId) {
            int c = calls.incrementAndGet();
            return new PipelineRunStatus(runId, c > 1 ? "Succeeded" : "InProgress", Instant.now(), null, null);
          }
        };
    AppConfig.Polling p = new AppConfig.Polling();
    p.initialIntervalMs = 1;
    p.maxIntervalMs = 2;
    p.timeoutMs = 100;
    Poller poller = new Poller(client, p);

    assertEquals("Succeeded", poller.waitForCompletion("r1", s -> {}).status());
  }
}
