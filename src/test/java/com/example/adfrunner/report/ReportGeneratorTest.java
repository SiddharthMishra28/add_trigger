package com.example.adfrunner.report;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReportGeneratorTest {
  @Test
  void rendersExpectedValues() {
    String json = "{\"name\":\"Alice\",\"items\":[1,2]}";
    String html =
        new ReportGenerator(ReportGenerator.defaultFreemarker(), new ObjectMapper())
            .generate(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                Map.of("pipelineRunId", "run-1", "pipelineName", "p", "adfStatus", "Succeeded", "elapsed", "12ms"));
    assertTrue(html.contains("run-1"));
    assertTrue(html.contains("Alice"));
  }
}
