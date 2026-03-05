package com.example.adfrunner.auth;

import com.example.adfrunner.config.AppConfig;
import com.example.adfrunner.model.Token;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** OAuth2 client credentials token provider for Azure AD v2 endpoint. */
public class AzureClientCredentialsTokenProvider implements TokenProvider {
  private final AppConfig.Azure azure;
  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;
  private final String tokenEndpoint;
  private final Map<String, Token> cache = new ConcurrentHashMap<>();

  public AzureClientCredentialsTokenProvider(
      AppConfig.Azure azure, HttpClient httpClient, ObjectMapper objectMapper) {
    this(
        azure,
        httpClient,
        objectMapper,
        "https://login.microsoftonline.com/" + azure.tenantId + "/oauth2/v2.0/token");
  }

  public AzureClientCredentialsTokenProvider(
      AppConfig.Azure azure, HttpClient httpClient, ObjectMapper objectMapper, String tokenEndpoint) {
    this.azure = azure;
    this.httpClient = httpClient;
    this.objectMapper = objectMapper;
    this.tokenEndpoint = tokenEndpoint;
  }

  @Override
  public Token getToken(String scope) {
    Token cached = cache.get(scope);
    if (cached != null && !cached.isExpiredWithBufferSeconds(60)) {
      return cached;
    }
    try {
      String body =
          "client_id="
              + enc(azure.clientId)
              + "&client_secret="
              + enc(azure.clientSecret)
              + "&grant_type=client_credentials"
              + "&scope="
              + enc(scope);
      HttpRequest request =
          HttpRequest.newBuilder()
              .uri(URI.create(tokenEndpoint))
              .header("Content-Type", "application/x-www-form-urlencoded")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build();
      HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() >= 400) {
        throw new IllegalStateException("Token acquisition failed with status " + response.statusCode());
      }
      JsonNode node = objectMapper.readTree(response.body());
      Token token =
          new Token(
              node.path("access_token").asText(),
              Instant.now().plusSeconds(node.path("expires_in").asLong(3600)));
      cache.put(scope, token);
      return token;
    } catch (IOException e) {
      throw new IllegalStateException("Unable to acquire token", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Unable to acquire token", e);
    }
  }

  private static String enc(String s) {
    return URLEncoder.encode(s, StandardCharsets.UTF_8);
  }
}
