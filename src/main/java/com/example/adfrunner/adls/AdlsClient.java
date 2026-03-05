package com.example.adfrunner.adls;

import java.io.InputStream;

/** Abstraction for ADLS Gen2 operations. */
public interface AdlsClient {
  InputStream readFile(String container, String path);

  void writeFile(String container, String path, InputStream content, boolean overwrite);

  boolean fileExists(String container, String path);

  void copyFile(String srcContainer, String srcPath, String tgtContainer, String tgtPath);
}
