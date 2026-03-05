package com.example.adfrunner.auth;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.adfrunner.config.AppConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.net.http.HttpClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AzureClientCredentialsTokenProviderTest {
  private WireMockServer wm;

  @BeforeEach
  void setUp() {
    wm = new WireMockServer(0);
    wm.start();
    configureFor("localhost", wm.port());
  }

  @AfterEach
  void tearDown() {
    wm.stop();
  }

  @Test
  void cachesTokenByScope() {
    wm.stubFor(post(urlEqualTo("/token")).willReturn(okJson("{\"access_token\":\"abc\",\"expires_in\":3600}")));

    AppConfig.Azure az = new AppConfig.Azure();
    az.clientId = "client";
    az.clientSecret = "secret";

    AzureClientCredentialsTokenProvider provider =
        new AzureClientCredentialsTokenProvider(
            az,
            HttpClient.newHttpClient(),
            new ObjectMapper(),
            "http://localhost:" + wm.port() + "/token");

    assertEquals("abc", provider.getToken("scope").accessToken());
    assertEquals("abc", provider.getToken("scope").accessToken());
    wm.verify(1, postRequestedFor(urlEqualTo("/token")));
  }
}
