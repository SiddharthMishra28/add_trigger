package com.example.adfrunner.util;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Utility that masks known secret-like keys. */
public final class SecretSanitizer {
  private static final Set<String> SECRET_KEYS =
      Set.of("clientsecret", "password", "token", "authorization", "secret", "key");

  private SecretSanitizer() {}

  public static Map<String, String> sanitize(Map<String, String> values) {
    return values.entrySet().stream()
        .collect(Collectors.toMap(Map.Entry::getKey, e -> sanitizePair(e.getKey(), e.getValue())));
  }

  public static String sanitizePair(String key, String value) {
    String lower = key.toLowerCase();
    return SECRET_KEYS.stream().anyMatch(lower::contains) ? "***" : value;
  }
}
