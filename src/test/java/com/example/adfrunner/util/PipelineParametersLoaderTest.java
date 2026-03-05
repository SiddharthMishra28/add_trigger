package com.example.adfrunner.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PipelineParametersLoaderTest {
  @Test
  void loadsFlatShape() throws Exception {
    Path file = Files.createTempFile("params-flat", ".json");
    Files.writeString(file, "{\"inputDate\":\"2026-03-05\",\"count\":1}");

    Map<String, Object> out = PipelineParametersLoader.load(file, new ObjectMapper());

    assertEquals("2026-03-05", out.get("inputDate"));
    assertEquals(1, out.get("count"));
  }

  @Test
  void loadsNestedParametersShape() throws Exception {
    Path file = Files.createTempFile("params-nested", ".json");
    Files.writeString(file, "{\"parameters\":{\"datasetPath\":\"incoming/data/file.json\"}}");

    Map<String, Object> out = PipelineParametersLoader.load(file, new ObjectMapper());

    assertEquals("incoming/data/file.json", out.get("datasetPath"));
  }
}
