package com.example.adfrunner.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Loads pipeline parameters from JSON files.
 *
 * <p>Supports both of the following JSON shapes:
 *
 * <ul>
 *   <li>Flat parameter map: {@code {"inputDate":"2026-03-05"}}
 *   <li>ADF createRun shape: {@code {"parameters":{"inputDate":"2026-03-05"}}
 * </ul>
 */
public final class PipelineParametersLoader {
  private PipelineParametersLoader() {}

  public static Map<String, Object> load(Path path, ObjectMapper mapper) throws IOException {
    Map<String, Object> parsed = mapper.readValue(path.toFile(), new TypeReference<Map<String, Object>>() {});
    Object nested = parsed.get("parameters");
    if (nested instanceof Map<?, ?> nestedMap) {
      @SuppressWarnings("unchecked")
      Map<String, Object> casted = (Map<String, Object>) nestedMap;
      return casted;
    }
    return parsed;
  }
}
