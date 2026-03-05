package com.example.adfrunner.config;

/** Root application configuration model. */
public class AppConfig {
  public Azure azure = new Azure();
  public Adf adf = new Adf();
  public Polling polling = new Polling();
  public Adls adls = new Adls();
  public Report report = new Report();
  public Logging logging = new Logging();

  public static class Azure {
    public String tenantId;
    public String clientId;
    public String clientSecret;
    public String subscriptionId;
    public String resourceGroup;
    public String dataFactoryName;
    public String storageAccount;
    public boolean useManagedIdentity;
  }

  public static class Adf {
    public String pipelineName;
    public String pipelineParametersFile = "pipelines/params.json";
    public String apiVersion = "2018-06-01";
    public String baseUrl = "https://management.azure.com";
  }

  public static class Polling {
    public long initialIntervalMs = 5000;
    public long maxIntervalMs = 300000;
    public long timeoutMs = 3600000;
    public int maxAttempts = 6;
    public long heartbeatMs = 15000;
  }

  public static class Adls {
    public String container;
    public String srcPathPrefix = "logs/input";
    public String tgtPathPrefix = "reports/output";
    public boolean localMode;
    public String localTargetDir = "target/out";
    public String sourceFileName = "input.json";
    public String targetFileName = "report.html";
  }

  public static class Report {
    public String templatePath = "templates/report.ftl";
    public boolean generateCssInline = true;
  }

  public static class Logging {
    public String level = "INFO";
    public String format = "text";
  }
}
