package com.example.adfrunner.adf;

import com.example.adfrunner.model.PipelineRunStatus;
import java.time.Instant;
import java.util.Map;

/** Alternate pluggable ADF client used for local tests and dry-run. */
public class StaticAdfClient implements AdfClient {
  @Override
  public String createPipelineRun(String pipelineName, Map<String, Object> parameters) {
    return "dryrun-" + pipelineName;
  }

  @Override
  public PipelineRunStatus getPipelineRun(String runId) {
    return new PipelineRunStatus(runId, "Succeeded", Instant.now(), Instant.now(), null);
  }
}
