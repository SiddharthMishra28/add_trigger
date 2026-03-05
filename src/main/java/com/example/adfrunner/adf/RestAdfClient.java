package com.example.adfrunner.adf;

import com.example.adfrunner.auth.TokenProvider;
import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.exception.AdfException;
import com.example.adfrunner.model.PipelineRunStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Data Factory REST API implementation. */
public class RestAdfClient implements AdfClient {
  private static final Logger log = LoggerFactory.getLogger(RestAdfClient.class);
  private final AppConfig config;
  private final TokenProvider tokenProvider;
  private final HttpClient httpClient;
  private final ObjectMapper mapper;

  public RestAdfClient(AppConfig config, TokenProvider tokenProvider, HttpClient httpClient, ObjectMapper mapper) {
    this.config = config;
    this.tokenProvider = tokenProvider;
    this.httpClient = httpClient;
    this.mapper = mapper;
  }

  @Override
  public String createPipelineRun(String pipelineName, Map<String, Object> parameters) {
    try {
      String url =
          String.format(
              "%s/subscriptions/%s/resourceGroups/%s/providers/Microsoft.DataFactory/factories/%s/pipelines/%s/createRun?api-version=%s",
              config.adf.baseUrl,
              config.azure.subscriptionId,
              config.azure.resourceGroup,
              config.azure.dataFactoryName,
              pipelineName,
              config.adf.apiVersion);
      String body = mapper.writeValueAsString(Map.of("parameters", parameters));
      HttpRequest request =
          HttpRequest.newBuilder()
              .uri(URI.create(url))
              .header("Authorization", "Bearer " + tokenProvider.getToken("https://management.azure.com/.default").accessToken())
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build();
      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      log.info("adf.createRun status={} body={}", response.statusCode(), response.body());
      if (response.statusCode() >= 400) {
        throw new AdfException("createRun failed status=" + response.statusCode() + " body=" + response.body());
      }
      JsonNode node = mapper.readTree(response.body());
      return node.path("runId").asText();
    } catch (IOException | InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new AdfException("Failed to invoke createRun", e);
    }
  }

  @Override
  public PipelineRunStatus getPipelineRun(String runId) {
    try {
      String url =
          String.format(
              "%s/subscriptions/%s/resourceGroups/%s/providers/Microsoft.DataFactory/factories/%s/pipelineruns/%s?api-version=%s",
              config.adf.baseUrl,
              config.azure.subscriptionId,
              config.azure.resourceGroup,
              config.azure.dataFactoryName,
              runId,
              config.adf.apiVersion);
      HttpRequest request =
          HttpRequest.newBuilder()
              .uri(URI.create(url))
              .header("Authorization", "Bearer " + tokenProvider.getToken("https://management.azure.com/.default").accessToken())
              .GET()
              .build();
      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() >= 400) {
        throw new AdfException("getPipelineRun failed status=" + response.statusCode());
      }
      JsonNode n = mapper.readTree(response.body());
      return new PipelineRunStatus(
          n.path("runId").asText(runId),
          n.path("status").asText(),
          parseInstant(n.path("runStart").asText(null)),
          parseInstant(n.path("runEnd").asText(null)),
          n.path("message").asText(null));
    } catch (IOException | InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new AdfException("Failed to fetch pipeline run", e);
    }
  }

  private Instant parseInstant(String raw) {
    return raw == null || raw.isBlank() ? null : Instant.parse(raw);
  }
}
