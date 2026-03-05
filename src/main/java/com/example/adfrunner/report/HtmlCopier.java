package com.example.adfrunner.report;

import com.example.adfrunner.adls.AdlsClient;

/** Copies existing HTML files as-is. */
public class HtmlCopier {
  private final AdlsClient adlsClient;

  public HtmlCopier(AdlsClient adlsClient) {
    this.adlsClient = adlsClient;
  }

  public void copy(String container, String srcPath, String targetPath) {
    adlsClient.copyFile(container, srcPath, container, targetPath);
  }
}
