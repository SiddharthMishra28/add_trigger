package com.example.adfrunner.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PathBuilderTest {
  @Test
  void deterministicWhenSeedProvided() {
    String a = PathBuilder.buildWithUuid("prefix", "f.json", "seed");
    String b = PathBuilder.buildWithUuid("prefix", "f.json", "seed");
    assertEquals(a, b);
  }
}
