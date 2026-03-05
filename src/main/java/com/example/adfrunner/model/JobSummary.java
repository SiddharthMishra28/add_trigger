package com.example.adfrunner.model;

/** Final structured output for CI parsing. */
public record JobSummary(
    String jobId,
    String pipelineRunId,
    String adfStatus,
    long elapsedMs,
    int filesProcessed,
    String reportPath) {}
