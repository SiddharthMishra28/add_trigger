package com.example.adfrunner.model;

import java.time.Instant;

/** Represents an OAuth token payload. */
public record Token(String accessToken, Instant expiresAt) {
  public boolean isExpiredWithBufferSeconds(long bufferSeconds) {
    return Instant.now().plusSeconds(bufferSeconds).isAfter(expiresAt);
  }
}
