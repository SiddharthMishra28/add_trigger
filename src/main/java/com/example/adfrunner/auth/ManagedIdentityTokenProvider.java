package com.example.adfrunner.auth;

import com.azure.core.credential.AccessToken;
import com.azure.core.credential.TokenRequestContext;
import com.azure.identity.DefaultAzureCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.example.adfrunner.model.Token;

/** Token provider based on DefaultAzureCredential (managed identity preferred). */
public class ManagedIdentityTokenProvider implements TokenProvider {
  private final DefaultAzureCredential credential;

  public ManagedIdentityTokenProvider() {
    this.credential = new DefaultAzureCredentialBuilder().build();
  }

  @Override
  public Token getToken(String scope) {
    AccessToken accessToken = credential.getToken(new TokenRequestContext().addScopes(scope)).block();
    if (accessToken == null) {
      throw new IllegalStateException("Managed identity returned null token");
    }
    return new Token(accessToken.getToken(), accessToken.getExpiresAt().toInstant());
  }
}
