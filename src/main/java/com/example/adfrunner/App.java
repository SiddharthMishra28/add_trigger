package com.example.adfrunner;

import com.example.adfrunner.adf.AdfClient;
import com.example.adfrunner.adf.RestAdfClient;
import com.example.adfrunner.adls.AdlsClient;
import com.example.adfrunner.adls.AzureAdlsClient;
import com.example.adfrunner.adls.LocalAdlsClient;
import com.example.adfrunner.auth.AzureClientCredentialsTokenProvider;
import com.example.adfrunner.auth.ManagedIdentityTokenProvider;
import com.example.adfrunner.auth.TokenProvider;
import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.config.ConfigLoader;
import com.example.adfrunner.exception.PipelineTimeoutException;
import com.example.adfrunner.model.JobSummary;
import com.example.adfrunner.model.PipelineRunStatus;
import com.example.adfrunner.polling.Poller;
import com.example.adfrunner.report.HtmlCopier;
import com.example.adfrunner.report.ReportGenerator;
import com.example.adfrunner.util.PathBuilder;
import com.example.adfrunner.util.TimerUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/** CLI entrypoint coordinating ADF trigger, polling, ADLS read, and report output. */
public class App {
  private static final Logger log = LoggerFactory.getLogger(App.class);

  public static void main(String[] args) throws Exception {
    String correlationId = UUID.randomUUID().toString();
    MDC.put("correlationId", correlationId);
    TimerUtil timer = new TimerUtil();
    ObjectMapper mapper = new ObjectMapper();
    AppConfig cfg = ConfigLoader.load(Path.of("application.yml"), ConfigLoader.parseOverrides(args));

    try {
      TokenProvider tokenProvider =
          cfg.azure.useManagedIdentity
              ? new ManagedIdentityTokenProvider()
              : new AzureClientCredentialsTokenProvider(cfg.azure, HttpClient.newHttpClient(), mapper);
      AdfClient adfClient = new RestAdfClient(cfg, tokenProvider, HttpClient.newHttpClient(), mapper);
      AdlsClient adlsClient = cfg.adls.localMode ? new LocalAdlsClient(Path.of(cfg.adls.localTargetDir)) : new AzureAdlsClient(cfg);
      Poller poller = new Poller(adfClient, cfg.polling);

      Map<String, Object> parameters =
          mapper.readValue(Path.of(cfg.adf.pipelineParametersFile).toFile(), new TypeReference<Map<String, Object>>() {});

      String runId = adfClient.createPipelineRun(cfg.adf.pipelineName, parameters);
      MDC.put("runId", runId);
      log.info("triggered pipeline runId={}", runId);
      PipelineRunStatus finalStatus = poller.waitForCompletion(runId, s -> log.info("poll status={} runId={}", s.status(), s.runId()));

      String sourcePath = PathBuilder.buildWithUuid(cfg.adls.srcPathPrefix, cfg.adls.sourceFileName, runId);
      String targetPath = PathBuilder.buildWithUuid(cfg.adls.tgtPathPrefix, cfg.adls.targetFileName, runId);
      if (!adlsClient.fileExists(cfg.adls.container, sourcePath)) {
        throw new IllegalStateException("Input file not found at " + sourcePath);
      }
      if (sourcePath.endsWith(".html")) {
        new HtmlCopier(adlsClient).copy(cfg.adls.container, sourcePath, targetPath);
      } else {
        String report =
            new ReportGenerator(ReportGenerator.defaultFreemarker(), mapper)
                .generate(
                    adlsClient.readFile(cfg.adls.container, sourcePath),
                    Map.of(
                        "pipelineName", cfg.adf.pipelineName,
                        "pipelineRunId", runId,
                        "adfStatus", finalStatus.status(),
                        "elapsed", timer.elapsedMs() + "ms"));
        adlsClient.writeFile(cfg.adls.container, targetPath, new ByteArrayInputStream(report.getBytes()), true);
      }

      JobSummary summary = new JobSummary(correlationId, runId, finalStatus.status(), timer.elapsedMs(), 1, targetPath);
      System.out.println(mapper.writeValueAsString(summary));
      if ("Failed".equalsIgnoreCase(finalStatus.status())) {
        System.exit(2);
      }
      System.exit(0);
    } catch (PipelineTimeoutException e) {
      log.error("Pipeline timed out", e);
      System.exit(3);
    } catch (IllegalArgumentException e) {
      log.error("Configuration invalid", e);
      System.exit(5);
    } catch (Exception e) {
      log.error("Execution failed", e);
      System.exit(4);
    } finally {
      MDC.clear();
    }
  }
}
