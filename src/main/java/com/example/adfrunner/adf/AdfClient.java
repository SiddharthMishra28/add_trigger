package com.example.adfrunner.adf;

import com.example.adfrunner.model.PipelineRunStatus;
import java.util.Map;

/** Abstraction for Data Factory pipeline operations. */
public interface AdfClient {
  String createPipelineRun(String pipelineName, Map<String, Object> parameters);

  PipelineRunStatus getPipelineRun(String runId);
}
