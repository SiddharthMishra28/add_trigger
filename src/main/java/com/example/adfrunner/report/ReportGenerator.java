package com.example.adfrunner.report;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Generates pretty HTML reports from JSON input using FreeMarker templates. */
public class ReportGenerator {
  private final Configuration freemarker;
  private final ObjectMapper objectMapper;

  public ReportGenerator(Configuration freemarker, ObjectMapper objectMapper) {
    this.freemarker = freemarker;
    this.objectMapper = objectMapper;
  }

  public String generate(InputStream jsonInput, Map<String, Object> metadata) {
    try {
      Map<String, Object> json =
          objectMapper.readValue(jsonInput.readAllBytes(), new TypeReference<Map<String, Object>>() {});
      Map<String, Object> model = new HashMap<>(metadata);
      model.put("jsonModel", json);
      Template template = freemarker.getTemplate("report.ftl");
      StringWriter out = new StringWriter();
      template.process(model, out);
      return out.toString();
    } catch (IOException | TemplateException e) {
      throw new IllegalStateException("Report generation failed", e);
    }
  }

  public static Configuration defaultFreemarker() {
    Configuration cfg = new Configuration(Configuration.VERSION_2_3_34);
    cfg.setClassLoaderForTemplateLoading(ReportGenerator.class.getClassLoader(), "templates");
    cfg.setDefaultEncoding(StandardCharsets.UTF_8.name());
    return cfg;
  }
}
