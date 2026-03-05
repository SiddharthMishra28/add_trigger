package com.example.adfrunner.model;

import java.time.Instant;

/** ADF pipeline run status payload. */
public record PipelineRunStatus(
    String runId, String status, Instant runStart, Instant runEnd, String message) {
  public boolean isTerminal() {
    return "Succeeded".equalsIgnoreCase(status)
        || "Failed".equalsIgnoreCase(status)
        || "Cancelled".equalsIgnoreCase(status);
  }
}
