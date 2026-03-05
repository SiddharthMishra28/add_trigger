package com.example.adfrunner.adf;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.adfrunner.auth.TokenProvider;
import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.model.Token;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.net.http.HttpClient;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RestAdfClientTest {
  private WireMockServer wm;

  @BeforeEach
  void before() {
    wm = new WireMockServer(0);
    wm.start();
    configureFor("localhost", wm.port());
  }

  @AfterEach
  void after() {
    wm.stop();
  }

  @Test
  void createAndPoll() {
    wm.stubFor(post(urlPathMatching(".*/createRun")).willReturn(okJson("{\"runId\":\"run-1\"}")));
    wm.stubFor(get(urlPathMatching(".*/pipelineruns/run-1")).willReturn(okJson("{\"runId\":\"run-1\",\"status\":\"Succeeded\"}")));

    AppConfig cfg = new AppConfig();
    cfg.adf.baseUrl = "http://localhost:" + wm.port();
    cfg.azure.subscriptionId = "sub";
    cfg.azure.resourceGroup = "rg";
    cfg.azure.dataFactoryName = "factory";

    TokenProvider provider = scope -> new Token("t", Instant.now().plusSeconds(100));
    RestAdfClient client = new RestAdfClient(cfg, provider, HttpClient.newHttpClient(), new ObjectMapper());

    String runId = client.createPipelineRun("pipe", Map.of("a", 1));
    assertEquals("run-1", runId);
    assertEquals("Succeeded", client.getPipelineRun(runId).status());
  }
}
