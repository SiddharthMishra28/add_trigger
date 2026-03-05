package com.example.adfrunner.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Loads app config from YAML, environment variables, and CLI overrides. */
public final class ConfigLoader {
  private ConfigLoader() {}

  public static AppConfig load(Path file, Map<String, String> cliOverrides) throws IOException {
    ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
    AppConfig config = Files.exists(file) ? yaml.readValue(Files.newInputStream(file), AppConfig.class) : new AppConfig();
    Map<String, String> env = System.getenv();
    applyEnv(config, env);
    applyCli(config, cliOverrides);
    return config;
  }

  public static Map<String, String> parseOverrides(String[] args) {
    Map<String, String> out = new HashMap<>();
    for (String arg : args) {
      if (arg.startsWith("--") && arg.contains("=")) {
        String[] split = arg.substring(2).split("=", 2);
        out.put(split[0], split[1]);
      }
    }
    return out;
  }

  private static void applyEnv(AppConfig c, Map<String, String> e) {
    c.azure.tenantId = e.getOrDefault("AZURE_TENANT_ID", c.azure.tenantId);
    c.azure.clientId = e.getOrDefault("AZURE_CLIENT_ID", c.azure.clientId);
    c.azure.clientSecret = e.getOrDefault("AZURE_CLIENT_SECRET", c.azure.clientSecret);
    c.azure.subscriptionId = e.getOrDefault("AZURE_SUBSCRIPTION_ID", c.azure.subscriptionId);
    c.azure.resourceGroup = e.getOrDefault("AZURE_RESOURCE_GROUP", c.azure.resourceGroup);
    c.azure.dataFactoryName = e.getOrDefault("ADF_FACTORY_NAME", c.azure.dataFactoryName);
    c.azure.storageAccount = e.getOrDefault("AZURE_STORAGE_ACCOUNT", c.azure.storageAccount);
    c.adf.pipelineName = e.getOrDefault("ADF_PIPELINE_NAME", c.adf.pipelineName);
    c.adls.sourceFileName = e.getOrDefault("ADLS_SOURCE_FILE", c.adls.sourceFileName);
    c.adls.targetFileName = e.getOrDefault("ADLS_TARGET_FILE", c.adls.targetFileName);
  }

  private static void applyCli(AppConfig c, Map<String, String> o) {
    c.adf.pipelineName = o.getOrDefault("adf.pipelineName", c.adf.pipelineName);
    c.adf.pipelineParametersFile = o.getOrDefault("adf.pipelineParametersFile", c.adf.pipelineParametersFile);
    c.adls.srcPathPrefix = o.getOrDefault("adls.srcPathPrefix", c.adls.srcPathPrefix);
    c.adls.tgtPathPrefix = o.getOrDefault("adls.tgtPathPrefix", c.adls.tgtPathPrefix);
    c.adls.sourceFileName = o.getOrDefault("adls.sourceFileName", c.adls.sourceFileName);
    c.adls.targetFileName = o.getOrDefault("adls.targetFileName", c.adls.targetFileName);
  }
}
