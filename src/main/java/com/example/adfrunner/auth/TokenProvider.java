package com.example.adfrunner.auth;

import com.example.adfrunner.model.Token;

/** Provides OAuth access tokens for Azure resources/scopes. */
public interface TokenProvider {
  Token getToken(String scope);
}
