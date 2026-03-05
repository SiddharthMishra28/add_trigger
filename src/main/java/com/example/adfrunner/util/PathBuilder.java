package com.example.adfrunner.util;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

/** Builds source/target paths with UUID components. */
public final class PathBuilder {
  private PathBuilder() {}

  public static String buildWithUuid(String prefix, String fileName, String seed) {
    UUID uuid = seed == null || seed.isBlank() ? UUID.randomUUID() : UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
    LocalDate date = LocalDate.now();
    return String.format("%s/%d/%02d/%02d/%s/%s", trim(prefix), date.getYear(), date.getMonthValue(), date.getDayOfMonth(), uuid, fileName);
  }

  private static String trim(String input) {
    return input == null ? "" : input.replaceAll("^/+|/+$", "");
  }
}
